package com.marche.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

import com.marche.dao.ProductDAO;
import com.marche.dao.StockDAO;
import com.marche.model.AdminUser;
import com.marche.model.Product;
import com.marche.model.StockImportRow;

/**
 * 管理：在庫のCSV一括更新。
 *
 *   GET  /admin/stock/import           … 取り込み画面
 *   GET  /admin/stock/import?export=1  … 今の在庫をCSVでダウンロード（Excelで編集する元データ）
 *   POST /admin/stock/import  action=preview … CSVを読み、全行をチェックして確認画面を出す（まだ反映しない）
 *   POST /admin/stock/import  action=apply   … 確認した内容を、1つのトランザクションでまとめて反映する
 *
 * ・CSVの形式は「商品ID,商品名,在庫数」（ダウンロードしたCSVと同じ）。「商品ID,在庫数」の2列でもよい。
 * ・商品名の列は読み飛ばす（目で確認するためだけの列）。
 * ・文字コードは、Excelの「CSV（コンマ区切り）」= Shift_JIS と「CSV UTF-8」の両方に対応する。
 * ・反映は StockDAO.adjustAll を使う（1行ずつ adjustment として履歴に残る。1件でも失敗したら全部取り消す）。
 */
@WebServlet("/admin/stock/import")
@MultipartConfig(maxFileSize = 1024 * 1024, maxRequestSize = 2 * 1024 * 1024)
public class AdminStockImportServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	/** 1回に取り込める行数 */
	private static final int MAX_ROWS = 2000;
	/** 在庫数の上限（在庫管理画面の手入力と同じ） */
	private static final int MAX_STOCK = 100000;

	private static final String VIEW = "/WEB-INF/views/admin/stock_import.jsp";
	private static final String SESSION_ROWS = "stockImportRows";
	private static final String SESSION_MESSAGE = "adminMessage";
	/** 日本語版Excelの「CSV（コンマ区切り）」の文字コード */
	private static final Charset SJIS = Charset.forName("Windows-31J");

	private final ProductDAO productDAO = new ProductDAO();
	private final StockDAO stockDAO = new StockDAO();

	// ------------------------------------------------------------
	// GET：取り込み画面 / CSVダウンロード
	// ------------------------------------------------------------
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		if ("1".equals(request.getParameter("export"))) {
			exportCsv(response);
			return;
		}

		// 前の処理のメッセージ（1回だけ表示する）
		HttpSession session = request.getSession(false);
		if (session != null) {
			Object message = session.getAttribute(SESSION_MESSAGE);
			if (message != null) {
				request.setAttribute("message", message);
				session.removeAttribute(SESSION_MESSAGE);
			}
		}
		request.setAttribute("maxRows", MAX_ROWS);
		request.getRequestDispatcher(VIEW).forward(request, response);
	}

	// ------------------------------------------------------------
	// POST：確認 / 反映
	// ------------------------------------------------------------
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		request.setAttribute("maxRows", MAX_ROWS);

		try {
			if ("apply".equals(request.getParameter("action"))) {
				apply(request, response);
			} else {
				preview(request, response);
			}
		} catch (IllegalStateException e) {
			// ファイルサイズの上限を超えたとき（@MultipartConfig の制限）
			showError(request, response, "ファイルが大きすぎます。1MBまでのCSVにしてください。");
		} catch (SQLException e) {
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "データベースエラーが発生しました。");
		}
	}

	/** CSVを読んで全行チェックし、確認画面を出す（DBの在庫はまだ変えない） */
	private void preview(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException, SQLException {

		Part part = request.getPart("file");
		if (part == null || part.getSize() == 0) {
			showError(request, response, "CSVファイルを選んでください。");
			return;
		}

		String text;
		try (InputStream in = part.getInputStream()) {
			text = decode(readAll(in));
		}

		List<StockImportRow> rows = new ArrayList<>();
		Set<Integer> seenIds = new HashSet<>();
		String[] lines = text.split("\\r\\n|\\r|\\n");

		for (int i = 0; i < lines.length; i++) {
			String line = lines[i];
			if (line.trim().isEmpty()) {
				continue;
			}
			List<String> cols = parseCsvLine(line);
			String idText = clean(cols.get(0));

			// 1行目が見出し（「商品ID」など数字でない）なら読み飛ばす
			if (rows.isEmpty() && i == 0 && !idText.matches("\\d+")) {
				continue;
			}
			if (rows.size() >= MAX_ROWS) {
				showError(request, response, "1回に取り込めるのは " + MAX_ROWS + " 行までです。ファイルを分けてください。");
				return;
			}

			StockImportRow row = new StockImportRow();
			row.setLineNo(i + 1);
			rows.add(row);

			// 在庫数の列：3列以上なら3列目、2列なら2列目
			String stockText = cols.size() >= 3 ? cols.get(2) : (cols.size() == 2 ? cols.get(1) : "");
			stockText = clean(stockText).replace(",", ""); // Excelの「1,000」のような桁区切りを外す

			if (!idText.matches("\\d{1,9}")) {
				row.setError("商品IDが数字になっていません");
				continue;
			}
			int productId = Integer.parseInt(idText);
			row.setProductId(productId);

			Product product = productDAO.findById(productId);
			if (product != null && !product.isDeleted()) {
				row.setProductName(product.getProductName());
				row.setCurrentStock(product.getStockCount());
			}

			if (!seenIds.add(productId)) {
				row.setError("同じ商品IDが前の行にもあります");
			} else if (product == null || product.isDeleted()) {
				row.setError("この商品IDの商品はありません");
			} else if (!stockText.matches("\\d{1,9}")) {
				row.setError("在庫数は 0 以上の整数で入力してください");
			} else {
				int newStock = Integer.parseInt(stockText);
				if (newStock > MAX_STOCK) {
					row.setError("在庫数は " + MAX_STOCK + " 以下にしてください");
				} else {
					row.setNewStock(newStock);
				}
			}
		}

		if (rows.isEmpty()) {
			showError(request, response, "取り込むデータがありません。CSVの中身を確認してください。");
			return;
		}

		int errorCount = 0;
		int changeCount = 0;
		for (StockImportRow r : rows) {
			if (r.isInvalid()) {
				errorCount++;
			} else if (r.isChanged()) {
				changeCount++;
			}
		}

		// エラーがなく、変更がある場合だけ、反映用にセッションへ入れる
		HttpSession session = request.getSession();
		if (errorCount == 0 && changeCount > 0) {
			session.setAttribute(SESSION_ROWS, rows);
		} else {
			session.removeAttribute(SESSION_ROWS);
		}

		request.setAttribute("rows", rows);
		request.setAttribute("errorCount", errorCount);
		request.setAttribute("changeCount", changeCount);
		request.setAttribute("fileName", part.getSubmittedFileName());
		request.getRequestDispatcher(VIEW).forward(request, response);
	}

	/** 確認した内容を、まとめて反映する */
	@SuppressWarnings("unchecked")
	private void apply(HttpServletRequest request, HttpServletResponse response)
			throws IOException, SQLException {

		HttpSession session = request.getSession(false);
		List<StockImportRow> rows = (session == null) ? null
				: (List<StockImportRow>) session.getAttribute(SESSION_ROWS);

		if (rows == null) {
			request.getSession().setAttribute(SESSION_MESSAGE,
					"確認した内容が見つかりませんでした。もう一度CSVを選んでください。");
			response.sendRedirect(request.getContextPath() + "/admin/stock/import");
			return;
		}
		session.removeAttribute(SESSION_ROWS); // 二重に反映しないように、先に消す

		// 変わる行だけを反映する
		List<StockImportRow> targets = new ArrayList<>();
		for (StockImportRow r : rows) {
			if (r.isChanged()) {
				targets.add(r);
			}
		}

		AdminUser admin = (AdminUser) session.getAttribute("loginAdmin");
		if (stockDAO.adjustAll(targets, admin.getAdminId())) {
			session.setAttribute(SESSION_MESSAGE, "CSVから " + targets.size() + " 件の在庫を更新しました。");
			response.sendRedirect(request.getContextPath() + "/admin/stock");
		} else {
			session.setAttribute(SESSION_MESSAGE,
					"更新できない商品があったため、すべて取り消しました（在庫は変わっていません）。");
			response.sendRedirect(request.getContextPath() + "/admin/stock/import");
		}
	}

	/** 今の在庫をCSVで出力する（Excelでそのまま開けるよう Shift_JIS） */
	private void exportCsv(HttpServletResponse response) throws IOException {
		List<Product> products;
		try {
			products = productDAO.findAll();
		} catch (SQLException e) {
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "データベースエラーが発生しました。");
			return;
		}

		String fileName = "stock_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
		response.setContentType("text/csv; charset=Windows-31J");
		response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

		PrintWriter out = response.getWriter();
		out.print("商品ID,商品名,在庫数\r\n");
		for (Product p : products) {
			out.print(p.getProductId() + "," + csvText(p.getProductName()) + "," + p.getStockCount() + "\r\n");
		}
		out.flush();
	}

	// ------------------------------------------------------------
	// 内部メソッド
	// ------------------------------------------------------------

	private void showError(HttpServletRequest request, HttpServletResponse response, String error)
			throws ServletException, IOException {
		request.setAttribute("importError", error);
		request.getRequestDispatcher(VIEW).forward(request, response);
	}

	private byte[] readAll(InputStream in) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		byte[] buf = new byte[8192];
		int n;
		while ((n = in.read(buf)) != -1) {
			out.write(buf, 0, n);
		}
		return out.toByteArray();
	}

	/**
	 * 文字コードを判定して文字列にする。
	 * BOMつきUTF-8 → UTF-8、UTF-8として正しく読める → UTF-8、それ以外 → Shift_JIS。
	 */
	private String decode(byte[] b) {
		if (b.length >= 3 && (b[0] & 0xFF) == 0xEF && (b[1] & 0xFF) == 0xBB && (b[2] & 0xFF) == 0xBF) {
			return new String(b, 3, b.length - 3, StandardCharsets.UTF_8);
		}
		try {
			return StandardCharsets.UTF_8.newDecoder()
					.onMalformedInput(CodingErrorAction.REPORT)
					.onUnmappableCharacter(CodingErrorAction.REPORT)
					.decode(ByteBuffer.wrap(b))
					.toString();
		} catch (CharacterCodingException e) {
			return new String(b, SJIS);
		}
	}

	/** CSVの1行を列に分ける（"..." で囲まれた中のコンマや "" にも対応） */
	private List<String> parseCsvLine(String line) {
		List<String> cols = new ArrayList<>();
		StringBuilder sb = new StringBuilder();
		boolean inQuotes = false;

		for (int i = 0; i < line.length(); i++) {
			char ch = line.charAt(i);
			if (inQuotes) {
				if (ch == '"') {
					if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
						sb.append('"');
						i++;
					} else {
						inQuotes = false;
					}
				} else {
					sb.append(ch);
				}
			} else if (ch == '"') {
				inQuotes = true;
			} else if (ch == ',') {
				cols.add(sb.toString());
				sb.setLength(0);
			} else {
				sb.append(ch);
			}
		}
		cols.add(sb.toString());
		return cols;
	}

	/** 前後の空白とBOM文字を取り除く */
	private String clean(String s) {
		return s == null ? "" : s.replace("\uFEFF", "").trim();
	}

	/**
	 * CSVに書く文字列を "..." で囲む。
	 * = + - @ で始まる文字はExcelが数式として実行しないよう、先頭に ' をつける。
	 */
	private String csvText(String s) {
		if (s == null) {
			return "\"\"";
		}
		if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) {
			s = "'" + s;
		}
		return "\"" + s.replace("\"", "\"\"") + "\"";
	}
}
