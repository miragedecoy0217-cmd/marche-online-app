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

  <!-- エラーメッセージ表示 -->
  <c:if test="${not empty errorMessage}">
    <div class="alert alert-danger"><c:out value="${errorMessage}"/></div>
  </c:if>

  <!-- ご注文商品一覧 -->
  <div class="card shadow-sm mb-4">
    <div class="card-header bg-white fw-bold">ご注文内容</div>
    <div class="card-body p-0">
      <table class="table mb-0 align-middle">
        <thead class="table-light">
          <tr>
            <th>商品名</th>
            <th class="text-end">単価</th>
            <th class="text-end">数量</th>
            <th class="text-end">小計</th>
          </tr>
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
  </div>

  <!-- 注文確定フォーム（POST /order/confirm） -->
  <form action="${pageContext.request.contextPath}/order/confirm" method="post" class="card shadow-sm">
    <div class="card-body">
      <input type="hidden" name="csrf_token" value="<c:out value='${csrfToken}'/>">

      <!-- 配送先ID -->
      <div class="mb-3">
        <label for="addressId" class="form-label fw-bold">配送先住所ID</label>
        <input type="number" id="addressId" name="address_id" class="form-control" required
               value="<c:out value='${param.address_id}'/>" placeholder="例: 1">
        <div class="form-text">登録済みの配送先IDを入力してください。</div>
      </div>

      <!-- 支払い方法選択 -->
      <div class="mb-3">
        <label class="form-label fw-bold d-block">支払い方法</label>
        <div class="form-check form-check-inline">
          <input class="form-check-input payment-radio" type="radio" name="payment_method" id="payCredit"
                 value="credit" ${param.payment_method == 'credit' || empty param.payment_method ? 'checked' : ''}>
          <label class="form-check-label" for="payCredit">クレジットカード</label>
        </div>
        <div class="form-check form-check-inline">
          <input class="form-check-input payment-radio" type="radio" name="payment_method" id="payTransfer"
                 value="transfer" ${param.payment_method == 'transfer' ? 'checked' : ''}>
          <label class="form-check-label" for="payTransfer">銀行振込</label>
        </div>
      </div>

      <!-- クレジットカード入力欄（模擬決済用） -->
      <div id="cardFields" class="border rounded p-3 bg-light mb-4">
        <div class="fw-bold mb-2">クレジットカード情報（テスト用）</div>
        <div class="row g-3">
          <div class="col-md-6">
            <label for="cardHolder" class="form-label">カード名義人</label>
            <input type="text" id="cardHolder" name="card_holder" class="form-control"
                   value="<c:out value='${param.card_holder}'/>" placeholder="TARO YAMADA">
          </div>
          <div class="col-md-6">
            <label for="cardNumber" class="form-label">カード番号</label>
            <input type="text" id="cardNumber" name="card_number" class="form-control"
                   value="<c:out value='${param.card_number}'/>" placeholder="4242424242424242">
          </div>
          <div class="col-md-6">
            <label for="cardExpiry" class="form-label">有効期限（MM/YY）</label>
            <input type="text" id="cardExpiry" name="card_expiry" class="form-control"
                   value="<c:out value='${param.card_expiry}'/>" placeholder="12/28">
          </div>
          <div class="col-md-6">
            <label for="cardCvc" class="form-label">セキュリティコード</label>
            <input type="text" id="cardCvc" name="card_cvc" class="form-control"
                   value="<c:out value='${param.card_cvc}'/>" placeholder="123">
          </div>
        </div>
      </div>

      <button type="submit" class="btn btn-primary btn-lg w-100">注文を確定する</button>
    </div>
  </form>
</div>

<script>
  (function () {
    const radios = document.querySelectorAll('.payment-radio');
    const cardFields = document.getElementById('cardFields');

    function toggleCardFields() {
      const selected = document.querySelector('.payment-radio:checked');
      cardFields.style.display = (selected && selected.value === 'credit') ? 'block' : 'none';
    }

    radios.forEach(radio => radio.addEventListener('change', toggleCardFields));
    toggleCardFields();
  })();
</script>
</body>
</html>