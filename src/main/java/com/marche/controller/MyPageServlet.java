package com.marche.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.marche.dao.OrderDAO;
import com.marche.model.Order;
import com.marche.model.User;

/**
 * マイページ（設計書 No.16・17）
 *   GET /mypage              … マイページのトップ
 *   GET /mypage/orders       … 注文履歴の一覧
 *   GET /mypage/orders/{id}  … 注文詳細（本人の注文だけ）
 */
@WebServlet("/mypage/*")
public class MyPageServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ログインしていなければログイン画面へ
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) session.getAttribute("loginUser");

        String pathInfo = request.getPathInfo();
        OrderDAO orderDAO = new OrderDAO();

        try {
            // マイページのトップ（新しい注文を5件まで渡す）
            if (pathInfo == null || "/".equals(pathInfo)) {
                List<Order> orderList = orderDAO.findByUserIdWithDetails(user.getUser_id());
                if (orderList.size() > 5) {
                    orderList = orderList.subList(0, 5);
                }
                request.setAttribute("orderList", orderList);
                request.getRequestDispatcher("/WEB-INF/views/mypage.jsp")
                        .forward(request, response);
                return;
            }

            String[] parts = pathInfo.substring(1).split("/");
            if (!"orders".equals(parts[0]) || parts.length > 2) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // 注文履歴の一覧
            if (parts.length == 1) {
                request.setAttribute("orders", orderDAO.findByUserIdWithDetails(user.getUser_id()));
                request.getRequestDispatcher("/WEB-INF/views/mypage_orders.jsp")
                        .forward(request, response);
                return;
            }

            // 注文詳細
            int orderId;
            try {
                orderId = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // 他人の注文は null になるので、存在しない場合と同じ404にする
            Order order = orderDAO.findByIdWithDetails(orderId, user.getUser_id());
            if (order == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("order", order);
            request.getRequestDispatcher("/WEB-INF/views/mypage_order_detail.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "データベースエラーが発生しました。");
        }
    }
}
