<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>在庫のCSV一括更新</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="${pageContext.request.contextPath}/css/admin.css" rel="stylesheet">
  <style>
    .table-scroll { max-height: 480px; overflow-y: auto; }
  </style>
</head>
<body class="bg-light">
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="container py-4">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3 mb-0">在庫のCSV一括更新</h1>
    <a href="${ctx}/admin/stock" class="btn btn-outline-secondary">在庫管理へ戻る</a>
  </div>

  <c:if test="${not empty message}">
    <div class="alert alert-info"><c:out value="${message}"/></div>
  </c:if>
  <c:if test="${not empty importError}">
    <div class="alert alert-danger"><c:out value="${importError}"/></div>
  </c:if>

  <!-- 手順とアップロード -->
  <div class="card shadow-sm mb-4">
    <div class="card-body">
      <ol class="mb-3">
        <li class="mb-2">
          今の在庫をCSVでダウンロードします。
          <a href="${ctx}/admin/stock/import?export=1" class="btn btn-sm btn-outline-success ms-2">📥 在庫CSVをダウンロード</a>
        </li>
        <li class="mb-2">
          Excelで開き、「在庫数」の列だけを書き換えて、CSV形式で保存します。
          <div class="small text-muted">「CSV（コンマ区切り）」「CSV UTF-8」のどちらでも読み込めます。商品名の列は変えても反映されません。</div>
        </li>
        <li>
          保存したCSVを選び、「内容を確認する」を押します。この時点では、在庫はまだ変わりません。
        </li>
      </ol>

      <form action="${ctx}/admin/stock/import" method="post" enctype="multipart/form-data"
            class="row g-2 align-items-end">
        <input type="hidden" name="action" value="preview">
        <div class="col-md-7">
          <label for="file" class="form-label small fw-bold mb-1">CSVファイル（1MB・${maxRows}行まで）</label>
          <input type="file" id="file" name="file" accept=".csv,text/csv" class="form-control" required>
        </div>
        <div class="col-md-3 d-grid">
          <button type="submit" class="btn btn-primary">内容を確認する</button>
        </div>
      </form>
    </div>
  </div>

  <!-- 確認結果 -->
  <c:if test="${not empty rows}">
    <h2 class="h5 mb-2">
      確認結果
      <small class="text-muted fs-6">（<c:out value="${fileName}"/>：${rows.size()} 行）</small>
    </h2>

    <c:choose>
      <c:when test="${errorCount > 0}">
        <div class="alert alert-danger">
          エラーの行が <strong>${errorCount} 行</strong>あります。CSVを直して、もう一度選んでください。
          <span class="d-block small">在庫はまだ変わっていません。エラーが1行でもあると、反映はできません。</span>
        </div>
      </c:when>
      <c:when test="${changeCount == 0}">
        <div class="alert alert-secondary">
          今の在庫と同じ内容なので、変更はありません。
        </div>
      </c:when>
      <c:otherwise>
        <div class="alert alert-success d-flex flex-wrap justify-content-between align-items-center gap-2">
          <div>
            <strong>${changeCount} 件</strong>の在庫が変わります。内容を確認して、反映してください。
            <span class="d-block small">反映すると、1件ずつ「調整」として在庫の履歴に残ります。</span>
          </div>
          <form action="${ctx}/admin/stock/import" method="post" enctype="multipart/form-data">
            <input type="hidden" name="action" value="apply">
            <button type="submit" class="btn btn-success">この内容で反映する（${changeCount} 件）</button>
          </form>
        </div>
      </c:otherwise>
    </c:choose>

    <div class="card shadow-sm">
      <div class="table-responsive table-scroll">
        <table class="table table-sm align-middle mb-0">
          <thead class="table-light sticky-top">
            <tr>
              <th>行</th><th>商品ID</th><th>商品名</th>
              <th class="text-end">今の在庫</th><th class="text-end">新しい在庫</th><th class="text-end">増減</th>
              <th>状態</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="r" items="${rows}">
              <tr class="${r.invalid ? 'table-danger' : (r.changed ? '' : 'text-muted')}">
                <td>${r.lineNo}</td>
                <td>${r.productId > 0 ? r.productId : ''}</td>
                <td><c:out value="${r.productName}"/></td>
                <c:choose>
                  <c:when test="${r.invalid}">
                    <td></td><td></td><td></td>
                    <td class="text-danger fw-bold"><c:out value="${r.error}"/></td>
                  </c:when>
                  <c:otherwise>
                    <td class="text-end">${r.currentStock}</td>
                    <td class="text-end fw-bold">${r.newStock}</td>
                    <td class="text-end">
                      <c:choose>
                        <c:when test="${r.diff > 0}"><span class="text-success">+${r.diff}</span></c:when>
                        <c:when test="${r.diff < 0}"><span class="text-danger">${r.diff}</span></c:when>
                        <c:otherwise>0</c:otherwise>
                      </c:choose>
                    </td>
                    <td>${r.changed ? '変更あり' : '変更なし'}</td>
                  </c:otherwise>
                </c:choose>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
  </c:if>
</div>
</body>
</html>
