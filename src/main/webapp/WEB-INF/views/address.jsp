<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>配送先管理 | マルシェオンライン</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4" style="max-width:720px;">
  <h1 class="h3 mb-3">配送先管理</h1>

  <c:if test="${not empty errorMessage}">
    <div class="alert alert-danger"><c:out value="${errorMessage}"/></div>
  </c:if>

  <c:if test="${empty addresses}">
    <p class="text-muted">配送先はまだ登録されていません。</p>
  </c:if>
  <c:forEach var="a" items="${addresses}">
    <div class="card card-body shadow-sm mb-2">
      <div>
        <strong><c:out value="${a.recipient}"/></strong>
        <c:if test="${not empty a.label}"><span class="text-muted">（<c:out value="${a.label}"/>）</span></c:if>
        <c:if test="${a.defaultAddress}"><span class="badge bg-primary">既定の住所</span></c:if>
      </div>
      <div>〒<c:out value="${a.postalCode}"/></div>
      <div><c:out value="${a.prefecture}"/> <c:out value="${a.addressLine}"/></div>
    </div>
  </c:forEach>

  <h2 class="h5 mt-4">新しい住所を追加</h2>
  <form action="${pageContext.request.contextPath}/address" method="post" class="card card-body shadow-sm">
    <input type="hidden" name="csrf_token" value="${csrfToken}">
    <label class="form-label">受取人の名前</label>
    <input name="recipient" class="form-control mb-3" maxlength="50" required value="<c:out value='${param.recipient}'/>">
    <label class="form-label">郵便番号</label>
    <input name="postalCode" class="form-control mb-3" placeholder="123-4567" pattern="[0-9]{3}-?[0-9]{4}" required value="<c:out value='${param.postalCode}'/>">
    <label class="form-label">都道府県</label>
    <input name="prefecture" class="form-control mb-3" maxlength="20" required value="<c:out value='${param.prefecture}'/>">
    <label class="form-label">市区町村・番地・建物名</label>
    <input name="addressLine" class="form-control mb-3" required value="<c:out value='${param.addressLine}'/>">
    <label class="form-label">呼び名（任意：自宅、会社など）</label>
    <input name="label" class="form-control mb-3" maxlength="20" value="<c:out value='${param.label}'/>">
    <div class="form-check mb-3">
      <input type="checkbox" name="isDefault" id="isDefault" class="form-check-input">
      <label for="isDefault" class="form-check-label">この住所を既定にする</label>
    </div>
    <button type="submit" class="btn btn-primary">追加する</button>
  </form>

  <p class="mt-3"><a href="${pageContext.request.contextPath}/mypage">マイページへ戻る</a></p>
</div>
</body>
</html>
