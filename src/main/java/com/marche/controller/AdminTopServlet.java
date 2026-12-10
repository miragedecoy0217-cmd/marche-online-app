package com.marche.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.marche.dao.SalesDAO;
import com.marche.model.SalesData;

@WebServlet("/admin/top")
public class AdminTopServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	/** 期間を指定しないときに表示する日数（今日を含めて30日） */
	private static final int DEFAULT_DAYS = 30;

	private final SalesDAO salesDAO = new SalesDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		LocalDate today = LocalDate.now();
		LocalDate yesterday = today.minusDays(1);
		LocalDate dayBefore = today.minusDays(2);

		// ---------- 期間指定（未指定・不正なら直近30日） ----------
		LocalDate defaultFrom = today.minusDays(DEFAULT_DAYS - 1);
		LocalDate from = defaultFrom;
		LocalDate to = today;

		String fromParam = request.getParameter("from");
		String toParam = request.getParameter("to");
		try {
			if (fromParam != null && !fromParam.isEmpty()) {
				from = LocalDate.parse(fromParam); // "yyyy-MM-dd"（input type="date" の形式）
			}
			if (toParam != null && !toParam.isEmpty()) {
				to = LocalDate.parse(toParam);
			}
			if (from.isAfter(to)) {
				request.setAttribute("salesError", "開始日には終了日より前の日付を指定してください。直近30日を表示しています。");
				from = defaultFrom;
				to = today;
			}
		} catch (DateTimeParseException e) {
			request.setAttribute("salesError", "日付の形式が正しくありません。直近30日を表示しています。");
			from = defaultFrom;
			to = today;
		}

		request.setAttribute("from", from.toString());
		request.setAttribute("to", to.toString());

		try {
			// ---------- 期間指定つきの一覧（表とプレビュー用） ----------
			List<SalesData> dailySales = salesDAO.findDaily(from, to);
			List<SalesData> monthlySales = salesDAO.findMonthly(from, to);
			List<SalesData> categorySales = salesDAO.findByCategory(from, to);
			List<SalesData> productSales = salesDAO.findByProduct(from, to);

			request.setAttribute("dailySales", dailySales);
			request.setAttribute("monthlySales", monthlySales);
			request.setAttribute("categorySales", categorySales);
			request.setAttribute("productSales", productSales);

			// ---------- サマリーカード（期間指定とは関係なく、常に同じ基準） ----------
			// 一覧が期間で絞られるようになったので、一覧から抜き出すのではなくDAOで直接集計する
			SalesData yesterdayTotal = salesDAO.findTotal(yesterday, yesterday);
			SalesData dayBeforeTotal = salesDAO.findTotal(dayBefore, dayBefore);
			SalesData todayTotal = salesDAO.findTotal(today, today);
			SalesData monthTotal = salesDAO.findTotal(today.withDayOfMonth(1), today);

			BigDecimal yesterdayAmount = amountOf(yesterdayTotal);
			BigDecimal dayBeforeAmount = amountOf(dayBeforeTotal);

			request.setAttribute("yesterdayLabel", yesterday.format(DateTimeFormatter.ofPattern("M/d")));
			request.setAttribute("yesterdayAmount", yesterdayAmount);
			request.setAttribute("yesterdayOrders", yesterdayTotal.getOrderCount());
			request.setAttribute("dayBeforeAmount", dayBeforeAmount);

			// 前日比（％）。一昨日が0円だと割り算できないので、セットしない → 画面では「比較データなし」
			if (dayBeforeAmount.signum() > 0) {
				BigDecimal diffRate = yesterdayAmount.subtract(dayBeforeAmount)
						.multiply(BigDecimal.valueOf(100))
						.divide(dayBeforeAmount, 1, RoundingMode.HALF_UP);
				request.setAttribute("yesterdayDiffRate", diffRate);
			}

			request.setAttribute("todayAmount", amountOf(todayTotal));
			request.setAttribute("todayOrders", todayTotal.getOrderCount());
			request.setAttribute("monthAmount", amountOf(monthTotal));
			request.setAttribute("monthOrders", monthTotal.getOrderCount());

		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("salesError", "売上データの取得中にエラーが発生しました。");
		}

		request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
	}

	/** 売上金額を取り出す（null のときは 0 にする） */
	private BigDecimal amountOf(SalesData s) {
		return (s != null && s.getTotalSales() != null) ? s.getTotalSales() : BigDecimal.ZERO;
	}
}
