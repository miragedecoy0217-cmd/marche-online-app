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

        // pathInfo は null（/mypage）、"/orders"、"/orders/5" のどれか
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || "/".equals(pathInfo)) {

        OrderDAO orderDAO = new OrderDAO();

        List<Order> orderList =
            orderDAO.findByUserIdWithDetails(user.getUser_id());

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

        try {
            OrderDAO orderDAO = new OrderDAO();

            if (parts.length == 1) {
                // 注文履歴の一覧
                List<Order> orders = orderDAO.findByUserIdWithDetails(user.getUser_id());
                request.setAttribute("orders", orders);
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

            Order order = orderDAO.findByIdWithDetails(orderId);

            // 他人の注文は見せない（存在しない場合と同じ404にして、存在も隠す）
            if (order == null || order.getUserId() != user.getUser_id()) {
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
    							

            // 他