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

import com.marche.dao.FavoriteDAO;
import com.marche.model.User;

@WebServlet("/favorite")
public class FavoriteServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private final FavoriteDAO favoriteDAO = new FavoriteDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession();
		User user = (User) session.getAttribute("loginUser");
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}
		if (session.getAttribute("csrfToken") == null) {
			session.setAttribute("csrfToken", UUID.randomUUID().toString());
		}
		try {
			request.setAttribute("favorites", favoriteDAO.findByUserId(user.getUser_id()));
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		request.getRequestDispatcher("/WEB-INF/views/favorite.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession();
		User user = (User) session.getAttribute("loginUser");
		if (user == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}
		String token = (String) session.getAttribute("csrfToken");
		if (token == null || !token.equals(request.getParameter("csrf_token"))) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		try {
			int productId = Integer.parseInt(request.getParameter("productId"));
			if ("remove".equals(request.getParameter("action"))) {
				favoriteDAO.remove(user.getUser_id(), productId);
			} else {
				favoriteDAO.add(user.getUser_id(), productId);
			}
		} catch (NumberFormatException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
			return;
		} catch (SQLException e) {
			throw new ServletException(e);
		}
		if ("remove".equals(request.getParameter("action"))) {
			response.sendRedirect(request.getContextPath() + "/favorite");
		} else {
			session.setAttribute("favoriteMessage", "お気に入りに追加しました 💖");
			response.sendRedirect(request.getContextPath() + "/products/" + request.getParameter("productId"));
		}
	}
}
