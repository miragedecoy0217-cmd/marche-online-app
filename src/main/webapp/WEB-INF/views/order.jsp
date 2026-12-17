<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>ご注文手続き - Marche Online</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4" style="max-width: 820px;">
  <div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="h3 mb-0">ご注文手続き</h1>
    <a href="${pageContext.request.contextPath}/cart" class="btn btn-outline-secondary">カートへ戻る</a>
  </div>

  <c:if test="${not empty errorMessage}">
    <div class="alert alert-danger"><c:out value="${errorMessage}"/></div>
  </c:if>

  <div class="card shadow-sm mb-4">
    <div class="card-header bg-white fw-bold">ご注文内容</div>
    <table class="table mb-0 align-middle">
      <thead class="table-light">
        <tr><th>商品名</th><th class="text-end">単価</th><th class="text-end">数量</th><th class="text-end">小計</th></tr>
      </thead>
      <tbody>
        <c:forEach var="item" items="${cartItems}">
          <tr>
            <td><c:out value="${item.productName}"/></td>
            <td class="text-end">¥<fmt:formatNumber value="${item.price}" pattern="#,##0"/></td>
            <td class="text-end">${item.quantity}</td>
            <td class="text-end">¥<fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/></td>
          </tr>
        </c:forEach>
      </tbody>
      <tfoot>
        <tr class="table-light">
          <th colspan="3" class="text-end">合計金額</th>
          <th class="text-end fs-5 text-primary">¥<fmt:formatNumber value="${totalAmount}" pattern="#,##0"/></th>
        </tr>
      </tfoot>
    </table>
  </div>

  <form action="${pageContext.request.contextPath}/order/confirm" method="post" class="card card-body shadow-sm">
    <input type="hidden" name="csrf_token" value="<c:out value='${csrfToken}'/>">

    <div class="mb-3">
      <div class="fw-bold mb-2">お届け先</div>
      <c:forEach var="a" items="${addresses}" varStatus="s">
        <label class="border rounded p-3 mb-2 d-block">
          <input type="radio" name="address_id" value="${a.addressId}" class="form-check-input me-2" required ${s.first ? 'checked' : ''}>
          <strong><c:out value="${a.recipient}"/></strong>
          <c:if test="${a.defaultAddress}"><span class="badge bg-primary">既定の住所</span></c:if>
          <div>〒<c:out value="${a.postalCode}"/> <c:out value="${a.prefecture}"/> <c:out value="${a.addressLine}"/></div>
        </label>
      </c:forEach>
      <c:if test="${empty addresses}">
        <div class="alert alert-warning">配送先が登録されていません。先に登録してください。</div>
      </c:if>
      <a href="${pageContext.request.contextPath}/address">配送先を追加する</a>
    </div>

    <div class="mb-3">
      <div class="fw-bold">支払い方法</div>
      <label class="me-3"><input type="radio" name="payment_method" value="credit" class="payment-radio" checked> クレジットカード</label>
      <label><input type="radio" name="payment_method" value="transfer" class="payment-radio"> 銀行振込</label>
    </div>

    <%-- テスト用の表示のみ。name を付けないので、カード情報はサーバーに送られない --%>
    <div id="cardFields" class="border rounded p-3 bg-light mb-3">
      <div class="fw-bold mb-2">クレジットカード情報（テスト用・本物は入力しないでください）</div>
      <input class="form-control mb-2" placeholder="カード名義人 TARO YAMADA">
      <input class="form-control mb-2" placeholder="カード番号 4242424242424242">
      <input class="form-control mb-2" placeholder="有効期限 MM/YY">
      <input class="form-control" placeholder="セキュリティコード 123">
    </div>

    <button type="submit" class="btn btn-primary btn-lg w-100" ${empty addresses ? 'disabled' : ''}>注文を確定する</button>
  </form>
</div>

<script>
  const cardFields = document.getElementById('cardFields');
  document.querySelectorAll('.payment-radio').forEach(r =>
    r.addEventListener('change', () => {
      cardFields.style.display = r.value === 'credit' ? 'block' : 'none';
    }));
</script>
</body>
</html>
