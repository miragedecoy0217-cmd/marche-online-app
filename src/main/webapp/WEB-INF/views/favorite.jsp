<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>お気に入り | マルシェオンライン</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4" style="max-width:720px;">
  <h1 class="h3 mb-3">お気に入り</h1>

  <c:if test="${empty favorites}">
    <p class="text-muted">お気に入りはまだありません。</p>
  </c:if>
  <c:forEach var="f" items="${favorites}">
    <div class="card card-body shadow-sm mb-2 flex-row align-items-center gap-3">
      <c:if test="${not empty f.imagePath}">
        <img src="${pageContext.request.contextPath}/${f.imagePath}" alt="" style="width:72px;height:72px;object-fit:cover;">
      </c:if>
      <div class="flex-grow-1">
        <a href="${pageContext.request.contextPath}/products/${f.productId}"><c:out value="${f.productName}"/></a>
        <div class="text-danger fw-bold">¥<fmt:formatNumber value="${f.price}" pattern="#,##0"/></div>
      </div>
      <form action="${pageContext.request.contextPath}/favorite" method="post">
        <input type="hidden" name="csrf_token" value="${sessionScope.csrfToken}">
        <input type="hidden" name="action" value="remove">
        <input type="hidden" name="productId" value="${f.productId}">
        <button type="submit" class="btn btn-sm btn-outline-danger">削除</button>
      </form>
    </div>
  </c:forEach>

  <p class="mt-3"><a href="${pageContext.request.contextPath}/mypage">マイページへ戻る</a></p>
</div>
</body>
</html>
