package com.marche.controller;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.marche.dao.CategoryDAO;
import com.marche.dao.ProductDAO;
import com.marche.dao.StockDAO;
import com.marche.model.AdminUser;
import com.marche.model.Category;
import com.marche.model.Product;

/**
 * 管理：在庫管理（設計書 No.29 / No.30）。
 *
 *   GET  /admin/stock  … 商品ごとの在庫一覧（検索・絞り込み・並び替え・page）＋ 在庫の履歴（直近）
 *        パラメータ：q（商品名 or ID）, category, filter（alert / out）, sort（stock）, page
 *   POST /admin/stock  … 在庫の調整（id, stock）。stock_history に履歴を残す
 *        調整のあとは、同じ検索条件・同じページの一覧へ戻る
 *
 * ・権限（superadmin / inventory）は AdminFilter でチェックする。
 * ・在庫の更新は StockDAO.adjustTo を使う（履歴も同じトランザクションで記録される）。
 *   ProductDAO の更新で stock_count を直接変えると、履歴に残らないので使わない。
 */
@WebServlet("/admin/stock")
public class AdminStockServlet extends HttpServlet {

	private static final int PAGE_SIZE = 10;
	/** この数以下の在庫は、画面で目立たせる */
	private static final int LOW_STOCK = 10;
	/** 入力できる在庫数の上限（入力ミスで、極端に大きな数字が入らないように） */
	private static final int MAX_STOCK = 100000;
	/** 履歴に表示する件数 */
	private static final int HISTORY_LIMIT = 20;
	/** 検索キーワードの最大文字数 */
	private static final int MAX_KEYWORD = 50;
	/** ページ番号を、今のページの前後いくつまで表示するか */
	private static final int PAGE_WINDOW = 2;

	private static final String VIEW_LIST = "/WEB-INF/views/admin/stock.jsp";
	private static final String SESSION_MESSAGE = "adminMessage";

	private final ProductDAO productDAO = new ProductDAO();
	private final StockDAO stockDAO = new StockDAO();
	private final CategoryDAO categoryDAO = new CategoryDAO();

	// ------------------------------------------------------------
	// GET：在庫一覧
	// ------------------------------------------------------------
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		try {
			// 検索条件（どれも、決まった形以外は「指定なし」として扱う）
			String q = normalizeKeyword(request.getParameter("q"));
			Integer categoryId = parseCategory(request.getParameter("category"));
			String filter = normalizeFilter(request.getParameter("filter"));
			String sort = normalizeSort(request.getParameter("sort"));
			int page = parsePage(request.getParameter("page"));

			int total = productDAO.countForStock(q, categoryId, filter, LOW_STOCK);
			int totalPages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
			page = Math.min(page, totalPages);

			request.setAttribute("products",
					productDAO.searchForStock(q, categoryId, filter, sort, LOW_STOCK, page, PAGE_SIZE));
			request.setAttribute("total", total);
			request.setAttribute("page", page);
			request.setAttribute("totalPages", totalPages);
			request.setAttribute("startPage", Math.max(1, page - PAGE_WINDOW));
			request.setAttribute("endPage", Math.min(totalPages, page + PAGE_WINDOW));

			// 画面に戻す検索条件
			request.setAttribute("q", q);
			request.setAttribute("categoryId", categoryId);
			request.setAttribute("filter", filter);
			request.setAttribute("sort", sort);
			request.setAttribute("filtered", !q.isEmpty() || categoryId != null || !filter.isEmpty());

			// ページ番号のリンク用（検索条件つき。末尾にページ番号をつなげて使う）
			String listQuery = buildListQuery(q, categoryId, filter, sort);
			request.setAttribute("pageLinkBase",
					"/admin/stock?" + (listQuery.isEmpty() ? "" : listQuery + "&") + "page=");

			// 対応が必要な商品の件数（検索条件に関係なく、全商品で数える）
			int[] alerts = productDAO.countStockAlerts(LOW_STOCK);
			request.setAttribute("outCount", alerts[0]);
			request.setAttribute("lowCount", alerts[1]);

			// カテゴリ一覧（プルダウン用）。一覧のカテゴリ列でも使えるよう「ID → 名前」の形にする
			Map<Integer, String> categories = new LinkedHashMap<>();
			for (Category c : categoryDAO.findAll()) {
				categories.put(c.getCategoryId(), c.getCategoryName());
			}
			request.setAttribute("categories", categories);
			request.setAttribute("lowStock", LOW_STOCK);
			request.setAttribute("maxStock", MAX_STOCK);
			request.setAttribute("history", stockDAO.findRecentHistory(HISTORY_LIMIT));

			// 調整のあとに出すメッセージ（1回だけ表示する）
			HttpSession session = request.getSession(false);
			if (session != null) {
				Object message = session.getAttribute(SESSION_MESSAGE);
				if (message != null) {
					request.setAttribute("message", message);
					session.removeAttribute(SESSION_MESSAGE);
				}
			}

			request.getRequestDispatcher(VIEW_LIST).forward(request, response);

		} catch (SQLException e) {
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "データベースエラーが発生しました。");
		}
	}

	// ------------------------------------------------------------
	// POST：在庫の調整
	// ------------------------------------------------------------
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		try {
			int id = Integer.parseInt(request.getParameter("id"));
			String stockParam = request.getParameter("stock");
			int newStock = Integer.parseInt(stockParam == null ? "" : stockParam.trim());

			AdminUser admin = (AdminUser) request.getSession().getAttribute("loginAdmin");

			Product product = productDAO.findById(id);
			if (product == null || product.isDeleted()) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND);
				return;
			}

			String message;
			if (newStock < 0 || newStock > MAX_STOCK) {
				message = "在庫数は 0 〜 " + MAX_STOCK + " の整数で入力してください。";
			} else {
				int before = stockDAO.getStock(id);
				if (!stockDAO.adjustTo(id, newStock, admin.getAdminId())) {
					response.sendError(HttpServletResponse.SC_NOT_FOUND);
					return;
				}
				if (before == newStock) {
					message = "「" + product.getProductName() + "」の在庫は、すでに " + newStock + " 個です（変更なし）。";
				} else {
					message = "「" + product.getProductName() + "」の在庫を " + before + " 個から "
							+ newStock + " 個に調整しました。";
				}
			}

			request.getSession().setAttribute(SESSION_MESSAGE, message);
			response.sendRedirect(request.getContextPath() + "/admin/stock" + backQuery(request));

		} catch (NumberFormatException e) {
			// 数字でない id や stock
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
		} catch (SQLException e) {
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "データベースエラーが発生しました。");
		}
	}

	// ------------------------------------------------------------
	// 内部メソッド
	// ------------------------------------------------------------

	private int parsePage(String s) {
		try {
			return Math.max(1, Integer.parseInt(s));
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	/** キーワード：前後の空白を取り、長すぎる分は切る。未指定は空文字。 */
	private String normalizeKeyword(String s) {
		if (s == null) {
			return "";
		}
		String k = s.trim();
		return k.length() > MAX_KEYWORD ? k.substring(0, MAX_KEYWORD) : k;
	}

	/** カテゴリ：正の整数だけ受け付ける。それ以外は null（指定なし）。 */
	private Integer parseCategory(String s) {
		try {
			int v = Integer.parseInt(s);
			return v > 0 ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/** 在庫の絞り込み："alert"（残りわずか・売り切れ）か "out"（売り切れのみ）だけ。それ以外は空文字。 */
	private String normalizeFilter(String s) {
		return ("alert".equals(s) || "out".equals(s)) ? s : "";
	}

	/** 並び順："stock"（在庫が少ない順）だけ。それ以外は空文字（ID順）。 */
	private String normalizeSort(String s) {
		return "stock".equals(s) ? s : "";
	}

	/**
	 * 検索条件を "q=…&category=…" の形にする（ページ番号は含まない）。
	 * 値はすべてURLエンコードするので、日本語のキーワードも安全に渡せる。
	 */
	private String buildListQuery(String q, Integer categoryId, String filter, String sort) {
		StringBuilder sb = new StringBuilder();
		appendParam(sb, "q", q);
		appendParam(sb, "category", categoryId == null ? "" : String.valueOf(categoryId));
		appendParam(sb, "filter", filter);
		appendParam(sb, "sort", sort);
		return sb.toString();
	}

	private void appendParam(StringBuilder sb, String name, String value) {
		if (value == null || value.isEmpty()) {
			return;
		}
		if (sb.length() > 0) {
			sb.append('&');
		}
		try {
			sb.append(name).append('=').append(URLEncoder.encode(value, "UTF-8"));
		} catch (UnsupportedEncodingException e) {
			// UTF-8 は必ず使えるので、ここには来ない
			throw new IllegalStateException(e);
		}
	}

	/**
	 * 調整のあと、元の一覧（同じ検索条件・同じページ）へ戻るための "?～" を返す。
	 * フォームから来た値は、GET と同じチェックを通してから組み立て直す。
	 */
	private String backQuery(HttpServletRequest request) {
		String listQuery = buildListQuery(
				normalizeKeyword(request.getParameter("q")),
				parseCategory(request.getParameter("category")),
				normalizeFilter(request.getParameter("filter")),
				normalizeSort(request.getParameter("sort")));
		int page = parsePage(request.getParameter("page"));

		return "?" + (listQuery.isEmpty() ? "" : listQuery + "&") + "page=" + page;
	}
}
