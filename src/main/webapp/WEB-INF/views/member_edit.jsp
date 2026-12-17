<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>会員情報変更 | マルシェオンライン</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4" style="max-width:600px;">
  <h1 class="h3 mb-3">会員情報変更</h1>

  <c:if test="${param.saved == '1' && empty errorMessage}">
    <div class="alert alert-success">変更を保存しました。</div>
  </c:if>
  <c:if test="${not empty errorMessage}">
    <div class="alert alert-danger"><c:out value="${errorMessage}"/></div>
  </c:if>

  <form action="${pageContext.request.contextPath}/member/edit" method="post" class="card card-body shadow-sm">
    <input type="hidden" name="csrf_token" value="${csrfToken}">
    <label class="form-label">名前</label>
    <input name="name" class="form-control mb-3" maxlength="50" required value="<c:out value='${name}'/>">
    <label class="form-label">メールアドレス</label>
    <input type="email" name="email" class="form-control mb-3" maxlength="100" required value="<c:out value='${email}'/>">
    <button type="submit" class="btn btn-primary">保存する</button>
  </form>

  <p class="mt-3"><a href="${pageContext.request.contextPath}/mypage">マイページへ戻る</a></p>
</div>
</body>
</html>
