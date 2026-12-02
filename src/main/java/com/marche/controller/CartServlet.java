package com.marche.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.marche.dao.CartDAO;
import com.marche.model.CartItem;
import com.marche.model.User;

@WebServlet(urlPatterns = {"/cart", "/cart/*"})
public class CartServlet extends HttpServlet {

    private CartDAO cartDAO = new CartDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User loginUser = (User) session.getAttribute("loginUser");
        List<CartItem> cartItems = cartDAO.findByUserID(loginUser.getUser_id());

        // 合計金額の計算
        int totalAmount = 0;
        for (CartItem item : cartItems) {
            totalAmount += item.getSubtotal();
        }

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("totalAmount", totalAmount);

        request.getRequestDispatcher("/WEB-INF/views/cart.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User loginUser = (User) session.getAttribute("loginUser");
        int userId = loginUser.getUser_id();
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/add")) {
            // 1. カート追加（POST /cart または /cart/add）
            int productId = Integer.parseInt(request.getParameter("productId"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            cartDAO.addOrUpdate(userId, productId, quantity);

        } else if (pathInfo.startsWith("/update/")) {
            // 2. 数量変更（POST /cart/update/{productId}）
            int productId = Integer.parseInt(pathInfo.substring("/update/".length()));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            cartDAO.updateQuantity(userId, productId, quantity);

        } else if (pathInfo.startsWith("/remove/")) {
            // 3. 商品削除（POST /cart/remove/{productId}）
            int productId = Integer.parseInt(pathInfo.substring("/remove/".length()));
            cartDAO.delete(userId, productId);
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }
}
