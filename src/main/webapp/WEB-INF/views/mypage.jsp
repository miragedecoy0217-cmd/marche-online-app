<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt"uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>マイページ | マルシェオンライン</title>

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

<style>
.site-header{
    background:#fff;
    border-bottom:1px solid #ddd;
}

.page-title{
    color:#1F2937;
    font-weight:bold;
}

.menu-card{
    border:none;
    border-radius:12px;
    box-shadow:0 2px 8px rgba(0,0,0,0.08);
    transition:0.3s;
}

.menu-card:hover{
    transform:translateY(-5px);
    box-shadow:0 8px 20px rgba(0,0,0,0.15);
}

.menu-icon{
    font-size:40px;
}

.user-box{
    background:#EFF6FF;
    border-radius:12px;
}
</style>
</head>

<body class="bg-light">

<!-- ヘッダー -->
<nav class="site-header navbar">
    <div class="container">

        <a class="navbar-brand" href="${ctx}/">
            <img src="${ctx}/images/rogoma-ku.png"
                 class="logo-img"
                 height="50"
                 alt="マルシェオンライン">
        </a>

        <div>
            <a href="${ctx}/cart" class="btn btn-outline-primary">
                🛒 カート
            </a>

            <a href="${ctx}/logout" class="btn btn-danger">
                ログアウト
            </a>
        </div>

    </div>
</nav>

<div class="container my-5">

    <h2 class="page-title mb-4">マイページ</h2>

    <!-- ユーザー情報 -->
    <div class="user-box p-4 mb-5">

        <h4>
            ようこそ
            <c:out value="${loginUser.name}" />
            さん
        </h4>

        <p class="mb-0 text-muted">
            お買い物をお楽しみください。
        </p>

    </div>

    <!-- メニュー -->
    <div class="row g-4">

        <div class="col-md-4">
            <a href="${ctx}/order/history"
               class="text-decoration-none">
                <div class="card menu-card text-center p-4">
                    <div class="menu-icon">📦</div>
                    <h5 class="mt-3">注文履歴</h5>
                    <p class="text-muted">
                        過去の注文を確認
                    </p>
                </div>
            </a>
        </div>

<%--
        <h3 class="fw-bold mt-5 mb-3">
    最近の注文
</h3>

<c:choose>

    <c:when test="${not empty orderList}">

        <table class="table table-striped">

            <thead>
            <tr>
                <th>注文番号</th>
                <th>注文日</th>
                <th>金額</th>
            </tr>
            </thead>

            <tbody>

            <c:forEach var="order"
                       items="${orderList}">

                <tr>

                    <td>${order.orderId}</td>

                    <td>
                        ${order.orderDate}
                    </td>

                    <td>
                        <fmt:formatNumber
                            value="${order.totalAmount}"
                            pattern="#,##0"/>
                        円
                    </td>

                </tr>

            </c:forEach>

            </tbody>

        </table>

        <div class="text-end">

            <a href="${ctx}/order/history"
               class="btn btn-outline-primary">

                すべての注文履歴を見る

            </a>

        </div>

    </c:when>

    <c:otherwise>

        <div class="alert alert-info">
            注文履歴はありません。
        </div>

    </c:otherwise>

</c:choose>
--%>
        <div class="col-md-4">
            <a href="${ctx}/member/edit"
               class="text-decoration-none">
                <div class="card menu-card text-center p-4">
                    <div class="menu-icon">👤</div>
                    <h5 class="mt-3">会員情報変更</h5>
                    <p class="text-muted">
                        登録情報の変更
                    </p>
                </div>
            </a>
        </div>

        <div class="col-md-4">
            <a href="${ctx}/address"
               class="text-decoration-none">
                <div class="card menu-card text-center p-4">
                    <div class="menu-icon">🏠</div>
                    <h5 class="mt-3">配送先管理</h5>
                    <p class="text-muted">
                        お届け先を管理
                    </p>
                </div>
            </a>
        </div>

        <div class="col-md-4">
            <a href="${ctx}/favorite"
               class="text-decoration-none">
                <div class="card menu-card text-center p-4">
                    <div class="menu-icon">❤️</div>
                    <h5 class="mt-3">お気に入り</h5>
                    <p class="text-muted">
                        保存した商品
                    </p>
                </div>
            </a>
        </div>

        <div class="col-md-4">
            <a href="${ctx}/cart"
               class="text-decoration-none">
                <div class="card menu-card text-center p-4">
                    <div class="menu-icon">🛒</div>
                    <h5 class="mt-3">カート</h5>
                    <p class="text-muted">
                        現在の商品を確認
                    </p>
                </div>
            </a>
        </div>

        <div class="col-md-4">
            <a href="${ctx}/logout"
               class="text-decoration-none">
                <div class="card menu-card text-center p-4">
                    <div class="menu-icon">🚪</div>
                    <h5 class="mt-3">ログアウト</h5>
                    <p class="text-muted">
                        サインアウト
                    </p>
                </div>
            </a>
        </div>

    </div>

</div>

<footer class="text-center text-muted py-4">
    © マルシェオンライン
</footer>

</body>
</html>