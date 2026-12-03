package com.marche.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
	private final SalesDAO salesDAO = new SalesDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		try {
			List<SalesData> dailySales = salesDAO.findDaily();
			List<SalesData> monthlySales = salesDAO.findMonthly();
			List<SalesData> categorySales = salesDAO.findByCategory();
			List<SalesData> productSales = salesDAO.findByProduct();

			// 本日の売上・注文件数を抽出
			String todayStr = LocalDate.now().toString(); // "2026-12-02"
			BigDecimal todayAmount = BigDecimal.ZERO;
			long todayOrders = 0;
			for (SalesData s : dailySales) {
				if (todayStr.equals(s.getLabel())) {
					todayAmount = s.getTotalSales() != null ? s.getTotalSales() : BigDecimal.ZERO;
					todayOrders = s.getOrderCount();
					break;
				}
			}

			// 今月の売上を抽出（labelが "2026-12" の形式を想定）
			String thisMonthStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
			BigDecimal monthAmount = BigDecimal.ZERO;
			long monthOrders = 0;
			for (SalesData s : monthlySales) {
				if (s.getLabel() != null && s.getLabel().startsWith(thisMonthStr)) {
					monthAmount = s.getTotalSales() != null ? s.getTotalSales() : BigDecimal.ZERO;
					monthOrders = s.getOrderCount();
					break;
				}
			}

			request.setAttribute("dailySales", dailySales);
			request.setAttribute("monthlySales", monthlySales);
			request.setAttribute("categorySales", categorySales);
			request.setAttribute("productSales", productSales);

			request.setAttribute("todayAmount", todayAmount);
			request.setAttribute("todayOrders", todayOrders);
			request.setAttribute("monthAmount", monthAmount);
			request.setAttribute("monthOrders", monthOrders);

		} catch (SQLException e) {
			e.printStackTrace();
			request.setAttribute("salesError", "売上データの取得中にエラーが発生しました。");
		}

		request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
	}
}
