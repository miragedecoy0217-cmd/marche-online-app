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

<title>注文詳細 | マルシェオンライン</title>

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

    <h2 class="page-title mb-4">注文詳細</h2>

    <div class="card order-card mb-4">
        <div class="card-body">

            <div class="d-flex justify-content-between flex-wrap">
                <div>
                    <div class="fw-bold">注文番号 <c:out value="${order.orderId}"/></div>
                    <div class="text-muted small">
                        注文日時
                        <c:out value="${fn:substring(fn:replace(order.orderAt, 'T', ' '), 0, 16)}"/>
                    </div>
                </div>

                <div>
                    <c:choose>
                        <c:when test="${order.status == 'pending'}"><span class="badge bg-secondary">受付中</span></c:when>
                        <c:when test="${order.status == 'confirmed'}"><span class="badge bg-info text-dark">確認済み</span></c:when>
                        <c:when test="${order.status == 'shipped'}"><span class="badge bg-primary">発送済み</span></c:when>
                        <c:when test="${order.status == 'delivered'}"><span class="badge bg-success">配達済み</span></c:when>
                        <c:when test="${order.status == 'cancelled'}"><span class="badge bg-danger">キャンセル</span></c:when>
                        <c:when test="${order.status == 'refunded'}"><span class="badge bg-warning text-dark">返金済み</span></c:when>
                        <c:otherwise><span class="badge bg-light text-dark"><c:out value="${order.status}"/></span></c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="mt-3 text-muted small">
                お支払い方法: <c:out value="${order.paymentMethod}"/>
            </div>

            <%-- キャンセルされた注文だけ、理由と日時を出す --%>
            <c:if test="${order.status == 'cancelled'}">
                <div class="alert alert-danger mt-3 mb-0">
                    この注文はキャンセルされました。
                    <c:if test="${not empty order.cancelReason}">
                        理由: <c:out value="${order.cancelReason}"/>
                    </c:if>
                </div>
            </c:if>

        </div>
    </div>

    <div class="card order-card mb-4">
        <div class="card-body">
            <h5 class="mb-3">ご注文の商品</h5>

            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead>
                        <tr>
                            <th>商品名</th>
                            <th class="text-end">単価</th>
                            <th class="text-end">数量</th>
                            <th class="text-end">小計</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="d" items="${order.details}">
                            <tr>
                                <td><c:out value="${d.productName}"/></td>
                                <td class="text-end"><fmt:formatNumber value="${d.unitPrice}" pattern="#,##0"/>円</td>
                                <td class="text-end"><c:out value="${d.quantity}"/></td>
                                <td class="text-end"><fmt:formatNumber value="${d.subtotal}" pattern="#,##0"/>円</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                    <tfoot>
                        <tr>
                            <th colspan="3" class="text-end">合計</th>
                            <th class="text-end">
                                <fmt:formatNumber value="${order.totalAmount}" pattern="#,##0"/>円
                            </th>
                        </tr>
                    </tfoot>
                </table>
            </div>
        </div>
    </div>

    <a href="${ctx}/mypage/orders" class="btn btn-outline-secondary">注文履歴へ戻る</a>

</div>

<footer class="text-center text-muted py-4">
    © マルシェオンライン
</footer>

</body>
</html>
