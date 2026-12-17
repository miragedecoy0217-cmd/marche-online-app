package com.marche.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.marche.dao.AddressDAO;
import com.marche.dao.CartDAO;
import com.marche.dao.OrderDAO;
import com.marche.model.Address;
import com.marche.model.CartItem;
import com.marche.model.Order;
import com.marche.model.User;
import com.marche.util.DBConnection;
import com.marche.util.MailUtil;

@WebServlet("/order/*")
public class OrderServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private CartDAO cartDAO = new CartDAO();
	private OrderDAO orderDAO = new OrderDAO();
	private AddressDAO addressDAO = new AddressDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String pathInfo = request.getPathInfo();

		// "/confirm" は、注文確定でエラーになって戻ってきた場合
		if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/confirm")) {
			HttpSession session = request.getSession();
			User loginUser = (User) session.getAttribute("loginUser");
			if (loginUser == null) {
				response.sendRedirect(request.getContextPath() + "/login");
				return;
			}

			List<CartItem> cartItems = cartDAO.findByUserID(loginUser.getUser_id());
			if (cartItems.isEmpty()) {
				response.sendRedirect(request.getContextPath() + "/cart");
				return;
			}

			String csrfToken = UUID.randomUUID().toString();
			session.setAttribute("csrfToken", csrfToken);
			request.setAttribute("csrfToken", csrfToken);

			int totalAmount = 0;
			for (CartItem item : cartItems) {
				totalAmount += item.getSubtotal();
			}

			try {
				request.setAttribute("addresses", addressDAO.findByUserId(loginUser.getUser_id()));
			} catch (SQLException e) {
				throw new ServletException(e);
			}
			request.setAttribute("cartItems", cartItems);
			request.setAttribute("totalAmount", totalAmount);
			request.getRequestDispatcher("/WEB-INF/views/order.jsp").forward(request, response);

		} else if ("/complete".equals(pathInfo)) {
			HttpSession session = request.getSession();
			if (session.getAttribute("loginUser") == null) {
				response.sendRedirect(request.getContextPath() + "/login");
				return;
			}
			request.setAttribute("orderId", session.getAttribute("lastOrderId"));
			session.removeAttribute("lastOrderId");
			request.getRequestDispatcher("/WEB-INF/views/order_complete.jsp").forward(request, response);

		} else if ("/history".equals(pathInfo)) {
			response.sendRedirect(request.getContextPath() + "/mypage/orders");

		} else {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		if (!"/confirm".equals(request.getPathInfo())) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		HttpSession session = request.getSession();
		User loginUser = (User) session.getAttribute("loginUser");
		if (loginUser == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}

		String sessionToken = (String) session.getAttribute("csrfToken");
		if (sessionToken == null || !sessionToken.equals(request.getParameter("csrf_token"))) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "CSRFトークンが一致しません。");
			return;
		}

		String addressStr = request.getParameter("address_id");
		String paymentMethod = request.getParameter("payment_method");
		if (addressStr == null || addressStr.trim().isEmpty() ||
				paymentMethod == null || (!paymentMethod.equals("credit") && !paymentMethod.equals("transfer"))) {
			request.setAttribute("errorMessage", "配送先または支払い方法が不正です。");
			doGet(request, response);
			return;
		}

		int addressId;
		try {
			addressId = Integer.parseInt(addressStr);
		} catch (NumberFormatException e) {
			request.setAttribute("errorMessage", "配送先の指定が不正です。");
			doGet(request, response);
			return;
		}

		// 自分の配送先かどうかを確認する
		boolean ownAddress = false;
		try {
			for (Address a : addressDAO.findByUserId(loginUser.getUser_id())) {
				if (a.getAddressId() == addressId) {
					ownAddress = true;
				}
			}
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		if (!ownAddress) {
			request.setAttribute("errorMessage", "配送先を選び直してください。");
			doGet(request, response);
			return;
		}

		List<CartItem> cartItems = cartDAO.findByUserID(loginUser.getUser_id());
		if (cartItems.isEmpty()) {
			response.sendRedirect(request.getContextPath() + "/cart");
			return;
		}

		Connection con = null;
		try {
			con = DBConnection.getConnection();
			con.setAutoCommit(false);

			BigDecimal totalAmount = BigDecimal.ZERO;
			for (CartItem item : cartItems) {
				totalAmount = totalAmount.add(BigDecimal.valueOf(item.getSubtotal()));
			}

			String lockSql = "SELECT stock_count FROM products WHERE product_id = ? FOR UPDATE";
			try (PreparedStatement psLock = con.prepareStatement(lockSql)) {
				for (CartItem item : cartItems) {
					psLock.setInt(1, item.getProductId());
					try (ResultSet rs = psLock.executeQuery()) {
						if (!rs.next() || rs.getInt("stock_count") < item.getQuantity()) {
							con.rollback();
							request.setAttribute("errorMessage", "「" + item.getProductName() + "」の在庫が不足しています。");
							doGet(request, response);
							return;
						}
					}
				}
			}

			String updateStockSql = "UPDATE products SET stock_count = stock_count - ? WHERE product_id = ?";
			try (PreparedStatement psStock = con.prepareStatement(updateStockSql)) {
				for (CartItem item : cartItems) {
					psStock.setInt(1, item.getQuantity());
					psStock.setInt(2, item.getProductId());
					psStock.addBatch();
				}
				psStock.executeBatch();
			}

			Order order = new Order();
			order.setUserId(loginUser.getUser_id());
			order.setAddressId(addressId);
			order.setTotalAmount(totalAmount);
			order.setStatus("pending");
			order.setPaymentMethod(paymentMethod);
			int orderId = orderDAO.insert(con, order);

			String detailSql = "INSERT INTO order_details (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
			try (PreparedStatement psDetail = con.prepareStatement(detailSql)) {
				for (CartItem item : cartItems) {
					psDetail.setInt(1, orderId);
					psDetail.setInt(2, item.getProductId());
					psDetail.setInt(3, item.getQuantity());
					psDetail.setBigDecimal(4, BigDecimal.valueOf(item.getPrice()));
					psDetail.addBatch();
				}
				psDetail.executeBatch();
			}

			try (PreparedStatement psCart = con.prepareStatement("DELETE FROM cart WHERE user_id = ?")) {
				psCart.setInt(1, loginUser.getUser_id());
				psCart.executeUpdate();
			}

			con.commit();

			// メール送信に失敗しても、確定した注文は取り消さない
			try {
				String toEmail = loginUser.getEmail();
				if (toEmail != null && !toEmail.trim().isEmpty()) {
					MailUtil.sendOrderConfirmation(toEmail, loginUser.getName(), orderId, totalAmount.intValue());
				}
			} catch (Exception mailEx) {
				mailEx.printStackTrace();
			}

			session.setAttribute("lastOrderId", orderId);
			response.sendRedirect(request.getContextPath() + "/order/complete");

		} catch (Exception e) {
			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ex) {
					ex.printStackTrace();
				}
			}
			e.printStackTrace();
			request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
		} finally {
			if (con != null) {
				try {
					con.setAutoCommit(true);
					con.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}
}
