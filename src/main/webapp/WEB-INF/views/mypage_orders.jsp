<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>注文履歴 | マルシェオンライン</title>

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
.order-card{
    border:none;
    border-radius:12px;
    box-shadow:0 2px 8px rgba(0,0,0,0.08);
}
</style>
</head>

<body class="bg-light">

<!-- ヘッダー -->
<nav class="site-header navbar">
    <div class="container">
        <a class="navbar-brand" href="${ctx}/">マルシェオンライン</a>
        <div>
            <a href="${ctx}/cart" class="btn btn-outline-primary">🛒 カート</a>
            <a href="${ctx}/mypage" class="btn btn-outline-secondary">マイページ</a>
        </div>
    </div>
</nav>

<div class="container my-5">

    <h2 class="page-title mb-4">注文履歴</h2>

    <c:choose>

        <%-- 注文が1件もないとき --%>
        <c:when test="${empty orders}">
            <div class="card order-card p-5 text-center">
                <p class="mb-3">まだ注文がありません。</p>
                <div>
                    <a href="${ctx}/products" class="btn btn-primary">商品を見る</a>
                </div>
            </div>
        </c:when>

        <c:otherwise>
            <c:forEach var="o" items="${orders}">
                <div class="card order-card mb-4">
                    <div class="card-body">

                        <div class="d-flex justify-content-between flex-wrap mb-3">
                            <div>
                                <div class="text-muted small">
                                    注文日時
                                    <c:out value="${fn:substring(fn:replace(o.orderAt, 'T', ' '), 0, 16)}"/>
                                </div>
                                <div class="fw-bold">注文番号 <c:out value="${o.orderId}"/></div>
                            </div>

                            <div class="text-end">
                                <c:choose>
                                    <c:when test="${o.status == 'pending'}"><span class="badge bg-secondary">受付中</span></c:when>
                                    <c:when test="${o.status == 'confirmed'}"><span class="badge bg-info text-dark">確認済み</span></c:when>
                                    <c:when test="${o.status == 'shipped'}"><span class="badge bg-primary">発送済み</span></c:when>
                                    <c:when test="${o.status == 'delivered'}"><span class="badge bg-success">配達済み</span></c:when>
                                    <c:when test="${o.status == 'cancelled'}"><span class="badge bg-danger">キャンセル</span></c:when>
                                    <c:when test="${o.status == 'refunded'}"><span class="badge bg-warning text-dark">返金済み</span></c:when>
                                    <c:otherwise><span class="badge bg-light text-dark"><c:out value="${o.status}"/></span></c:otherwise>
                                </c:choose>
                                <div class="fw-bold mt-1">
                                    合計 <fmt:formatNumber value="${o.totalAmount}" pattern="#,##0"/>円
                                </div>
                            </div>
                        </div>

                        <%-- 商品の一覧 --%>
                        <ul class="list-unstyled mb-3">
                            <c:forEach var="d" items="${o.details}">
                                <li>
                                    <c:out value="${d.productName}"/>
                                    × <c:out value="${d.quantity}"/>
                                </li>
                            </c:forEach>
                        </ul>

                        <a href="${ctx}/mypage/orders/${o.orderId}" class="btn btn-outline-primary btn-sm">
                            注文の詳細を見る
                        </a>

                    </div>
                </div>
            </c:forEach>
        </c:otherwise>

    </c:choose>

    <a href="${ctx}/mypage" class="btn btn-link">マイページへ戻る</a>

</div>

<footer class="text-center text-muted py-4">
    © マルシェオンライン
</footer>

</body>
</html>
