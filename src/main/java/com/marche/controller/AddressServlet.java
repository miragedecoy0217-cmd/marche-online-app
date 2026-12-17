package com.marche.controller;

import java.io.IOException;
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
import com.marche.model.Address;
import com.marche.model.User;

@WebServlet("/address")
public class AddressServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final AddressDAO addressDAO = new AddressDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		User user = loginUser(request);
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}
		show(request, response, user);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		User user = loginUser(request);
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}

		String token = (String) request.getSession().getAttribute("csrfToken");
		if (token == null || !token.equals(request.getParameter("csrf_token"))) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}

		Address a = new Address();
		a.setUserId(user.getUser_id());
		a.setLabel(value(request, "label"));
		a.setRecipient(value(request, "recipient"));
		a.setPostalCode(value(request, "postalCode"));
		a.setPrefecture(value(request, "prefecture"));
		a.setAddressLine(value(request, "addressLine"));

		if (a.getRecipient().isEmpty() || a.getPrefecture().isEmpty() || a.getAddressLine().isEmpty()
				|| a.getRecipient().length() > 50 || a.getPrefecture().length() > 20
				|| a.getLabel().length() > 20
				|| !a.getPostalCode().matches("[0-9]{3}-?[0-9]{4}")) {
			request.setAttribute("errorMessage", "入力内容を確認してください（郵便番号は 123-4567 の形式です）。");
			show(request, response, user);
			return;
		}

		try {
			// 1件目の住所は、自動で既定にする
			a.setDefaultAddress(request.getParameter("isDefault") != null
					|| addressDAO.findByUserId(user.getUser_id()).isEmpty());
			addressDAO.insert(a);
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		response.sendRedirect(request.getContextPath() + "/address");
	}

	private void show(HttpServletRequest request, HttpServletResponse response, User user)
			throws ServletException, IOException {
		HttpSession session = request.getSession();
		String token = (String) session.getAttribute("csrfToken");
		if (token == null) {
			token = UUID.randomUUID().toString();
			session.setAttribute("csrfToken", token);
		}
		request.setAttribute("csrfToken", token);

		try {
			List<Address> addresses = addressDAO.findByUserId(user.getUser_id());
			request.setAttribute("addresses", addresses);
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		request.getRequestDispatcher("/WEB-INF/views/address.jsp").forward(request, response);
	}

	private User loginUser(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session == null ? null : (User) session.getAttribute("loginUser");
	}

	private String value(HttpServletRequest request, String name) {
		String v = request.getParameter(name);
		return v == null ? "" : v.trim();
	}
}
