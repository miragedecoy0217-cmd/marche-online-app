package com.marche.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.marche.dao.UserDAO;
import com.marche.model.User;

@WebServlet("/member/edit")
public class MemberEditServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final UserDAO userDAO = new UserDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		User user = loginUser(request);
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}
		request.setAttribute("name", user.getName());
		request.setAttribute("email", user.getEmail());
		show(request, response);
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

		String name = value(request, "name");
		String email = value(request, "email");
		request.setAttribute("name", name);
		request.setAttribute("email", email);

		if (name.isEmpty() || name.length() > 50 || email.length() > 100
				|| !email.matches("[^@\\s]+@[^@\\s]+")) {
			request.setAttribute("errorMessage", "名前とメールアドレスを正しく入力してください。");
			show(request, response);
			return;
		}

		try {
			User other = userDAO.findByEmail(email);
			if (other != null && other.getUser_id() != user.getUser_id()) {
				request.setAttribute("errorMessage", "このメールアドレスは使えません。");
				show(request, response);
				return;
			}
			userDAO.updateProfile(user.getUser_id(), name, email);
		} catch (SQLException e) {
			throw new ServletException(e);
		}

		// 画面の「ようこそ○○さん」にも反映する
		user.setName(name);
		user.setEmail(email);
		request.getSession().setAttribute("loginUser", user);
		response.sendRedirect(request.getContextPath() + "/member/edit?saved=1");
	}

	private void show(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession();
		String token = (String) session.getAttribute("csrfToken");
		if (token == null) {
			token = UUID.randomUUID().toString();
			session.setAttribute("csrfToken", token);
		}
		request.setAttribute("csrfToken", token);
		request.getRequestDispatcher("/WEB-INF/views/member_edit.jsp").forward(request, response);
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
