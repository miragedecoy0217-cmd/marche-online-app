<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>在庫管理</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/admin.css" rel="stylesheet">
</head>
<body class="bg-light">
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0">
      在庫管理
      <small class="text-muted fs-6">${filtered ? '該当' : '全'} ${total} 件</small>
    </h1>
    <div class="d-flex gap-2">
      <a href="${ctx}/admin/stock/import" class="btn btn-primary">CSVで一括更新</a>
      <a href="${ctx}/admin/top" class="btn btn-outline-secondary">ダッシュボードへ</a>
    </div>
  </div>

  <!-- 調整の結果メッセージ -->
  <c:if test="${not empty message}">
    <div class="alert alert-info"><c:out value="${message}"/></div>
  </c:if>

  <!-- 対応が必要な商品のお知らせ（全商品で数える） -->
  <c:if test="${outCount > 0 || lowCount > 0}">
    <div class="alert alert-warning d-flex flex-wrap justify-content-between align-items-center gap-2">
      <div>
        <c:if test="${outCount > 0}"><span class="badge bg-danger me-1">売り切れ ${outCount} 件</span></c:if>
        <c:if test="${lowCount > 0}"><span class="badge bg-warning text-dark me-1">残りわずか ${lowCount} 件</span></c:if>
        補充が必要な商品があります。
      </div>
      <a href="${ctx}/admin/stock?filter=alert&amp;sort=stock" class="btn btn-sm btn-warning">
        在庫が少ない順に見る
      </a>
    </div>
  </c:if>

  <!-- 検索・絞り込み -->
  <div class="card shadow-sm mb-3">
    <div class="card-body">
      <form method="get" action="${ctx}/admin/stock" class="row g-2 align-items-end">
        <div class="col-md-4">
          <label for="q" class="form-label small fw-bold mb-1">商品名・商品ID</label>
          <input type="search" id="q" name="q" class="form-control form-control-sm"
                 value="<c:out value='${q}'/>" maxlength="50" placeholder="例：りんご、12">
        </div>
        <div class="col-md-3">
          <label for="category" class="form-label small fw-bold mb-1">カテゴリ</label>
          <select id="category" name="category" class="form-select form-select-sm">
            <option value="">すべて</option>
            <c:forEach var="cat" items="${categories}">
              <option value="${cat.key}" ${cat.key == categoryId ? 'selected' : ''}><c:out value="${cat.value}"/></option>
            </c:forEach>
          </select>
        </div>
        <div class="col-md-2">
          <label for="filter" class="form-label small fw-bold mb-1">在庫の状態</label>
          <select id="filter" name="filter" class="form-select form-select-sm">
            <option value="">すべて</option>
            <option value="alert" ${filter == 'alert' ? 'selected' : ''}>残りわずか・売り切れ</option>
            <option value="out" ${filter == 'out' ? 'selected' : ''}>売り切れのみ</option>
          </select>
        </div>
        <div class="col-md-2">
          <label for="sort" class="form-label small fw-bold mb-1">並び順</label>
          <select id="sort" name="sort" class="form-select form-select-sm">
            <option value="">ID順</option>
            <option value="stock" ${sort == 'stock' ? 'selected' : ''}>在庫が少ない順</option>
          </select>
        </div>
        <div class="col-md-1 d-grid">
          <button type="submit" class="btn btn-sm btn-primary">検索</button>
        </div>
      </form>
      <c:if test="${filtered || not empty sort}">
        <div class="mt-2">
          <a href="${ctx}/admin/stock" class="small">条件をクリア</a>
        </div>
      </c:if>
    </div>
  </div>

  <p class="text-muted small">
    在庫が ${lowStock} 個以下の商品は黄色、0 個は「売り切れ」と表示します。
    数字を入れて「調整」を押すと、在庫をその数にそろえ、履歴に記録します。
  </p>

  <!-- 在庫一覧 -->
  <div class="card shadow-sm">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-dark">
          <tr><th>ID</th><th>商品名</th><th>カテゴリ</th><th class="text-end">在庫</th><th></th><th>在庫を調整</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${products}">
            <tr class="${p.stockCount > 0 && p.stockCount <= lowStock ? 'table-warning' : ''}">
              <td>${p.productId}</td>
              <td><c:out value="${p.productName}"/></td>
              <td class="small"><c:out value="${categories[p.categoryId]}"/></td>
              <td class="text-end">${p.stockCount}</td>
              <td>
                <c:choose>
                  <c:when test="${p.stockCount <= 0}"><span class="badge bg-danger">売り切れ</span></c:when>
                  <c:when test="${p.stockCount <= lowStock}"><span class="badge bg-warning text-dark">残りわずか</span></c:when>
                </c:choose>
              </td>
              <td>
                <form action="${ctx}/admin/stock" method="post" class="d-inline-flex gap-1">
                  <input type="hidden" name="id" value="${p.productId}">
                  <!-- 調整のあと、同じ検索条件・同じページに戻るための値 -->
                  <input type="hidden" name="q" value="<c:out value='${q}'/>">
                  <input type="hidden" name="category" value="${categoryId}">
                  <input type="hidden" name="filter" value="${filter}">
                  <input type="hidden" name="sort" value="${sort}">
                  <input type="hidden" name="page" value="${page}">
                  <input type="number" name="stock" value="${p.stockCount}" min="0" max="${maxStock}"
                         class="form-control form-control-sm" style="width:100px;" required
                         aria-label="<c:out value='${p.productName}'/> の在庫数">
                  <button type="submit" class="btn btn-sm btn-outline-primary">調整</button>
                </form>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty products}">
            <tr>
              <td colspan="6" class="text-center text-muted py-4">
                ${filtered ? '条件に合う商品はありません。' : '商品がまだ登録されていません。'}
              </td>
            </tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>

  <!-- ページ番号（今のページの前後だけ表示） -->
  <c:if test="${totalPages > 1}">
    <nav class="mt-3" aria-label="ページ">
      <ul class="pagination justify-content-center flex-wrap mb-0">
        <li class="page-item ${page <= 1 ? 'disabled' : ''}">
          <a class="page-link" href="${ctx}${pageLinkBase}${page - 1}">前へ</a>
        </li>
        <c:if test="${startPage > 1}">
          <li class="page-item"><a class="page-link" href="${ctx}${pageLinkBase}1">1</a></li>
          <c:if test="${startPage > 2}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
        </c:if>
        <c:forEach var="i" begin="${startPage}" end="${endPage}">
          <li class="page-item ${i == page ? 'active' : ''}">
            <a class="page-link" href="${ctx}${pageLinkBase}${i}">${i}</a>
          </li>
        </c:forEach>
        <c:if test="${endPage < totalPages}">
          <c:if test="${endPage < totalPages - 1}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
          <li class="page-item"><a class="page-link" href="${ctx}${pageLinkBase}${totalPages}">${totalPages}</a></li>
        </c:if>
        <li class="page-item ${page >= totalPages ? 'disabled' : ''}">
          <a class="page-link" href="${ctx}${pageLinkBase}${page + 1}">次へ</a>
        </li>
      </ul>
    </nav>
  </c:if>

  <!-- 在庫の履歴（直近） -->
  <h2 class="h5 mt-5 mb-2">在庫の履歴（直近）</h2>
  <div class="card shadow-sm">
    <div class="table-responsive">
      <table class="table table-sm align-middle mb-0">
        <thead class="table-light">
          <tr><th>日時</th><th>商品</th><th class="text-end">増減</th><th>理由</th><th>担当</th><th>注文</th></tr>
        </thead>
        <tbody>
          <c:forEach var="h" items="${history}">
            <tr>
              <td><c:out value="${fn:substring(fn:replace(h.createdAt, 'T', ' '), 0, 16)}"/></td>
              <td><c:out value="${h.productName}"/></td>
              <td class="text-end">
                <c:choose>
                  <c:when test="${h.changeQty > 0}"><span class="text-success">+${h.changeQty}</span></c:when>
                  <c:otherwise><span class="text-danger">${h.changeQty}</span></c:otherwise>
                </c:choose>
              </td>
              <td>
                <c:choose>
                  <c:when test="${h.reason == 'purchase'}">入荷</c:when>
                  <c:when test="${h.reason == 'order'}">注文</c:when>
                  <c:when test="${h.reason == 'cancel'}">キャンセル戻し</c:when>
                  <c:when test="${h.reason == 'adjustment'}">調整</c:when>
                  <c:when test="${h.reason == 'loss'}">廃棄・ロス</c:when>
                  <c:otherwise><c:out value="${h.reason}"/></c:otherwise>
                </c:choose>
              </td>
              <td><c:out value="${empty h.adminName ? '―' : h.adminName}"/></td>
              <td><c:if test="${not empty h.orderId}">#${h.orderId}</c:if></td>
            </tr>
          </c:forEach>
          <c:if test="${empty history}">
            <tr><td colspan="6" class="text-center text-muted py-3">履歴はまだありません。</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>
</div>
</body>
</html>
