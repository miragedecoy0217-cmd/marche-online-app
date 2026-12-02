<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>管理ダッシュボード - Marche Online</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <style>
    /* 長時間作業でも目が疲れにくい落ち着いた背景色 */
    body {
      background-color: #f4f6f9;
      color: #212529;
    }
    /* 管理メニューカードのホバー演出 */
    .menu-card {
      transition: transform 0.15s ease, box-shadow 0.15s ease;
      border-top: 4px solid #0d6efd;
    }
    .menu-card:hover {
      transform: translateY(-3px);
      box-shadow: 0 .5rem 1rem rgba(0, 0, 0, .1) !important;
    }
    .csv-btn {
      min-width: 170px;
      text-align: left;
    }
  </style>
</head>
<body>

  <!-- 上部ナビゲーションヘッダー -->
  <nav class="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
    <div class="container">
      <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/admin/top">
        Marche Online 管理画面
      </a>
      <div class="d-flex align-items-center gap-3 ms-auto">
        <span class="text-light small d-none d-sm-inline">
          <c:out value="${loginAdmin.name}"/> さん
          <span class="badge bg-secondary ms-1"><c:out value="${loginAdmin.role}"/></span>
        </span>
        <a href="${pageContext.request.contextPath}/index" class="btn btn-outline-light btn-sm">
          ショップ画面へ
        </a>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger btn-sm">
          ログアウト
        </a>
      </div>
    </div>
  </nav>

  <!-- メインコンテンツ -->
  <div class="container py-4">

    <!-- ウェルカムバナー -->
    <div class="card border-0 shadow-sm mb-4">
      <div class="card-body p-4">
        <h1 class="h3 fw-bold mb-2">管理ダッシュボード</h1>
        <p class="text-muted mb-0">
          ようこそ、<strong><c:out value="${loginAdmin.name}"/></strong> さん（権限：<c:out value="${loginAdmin.role}"/>）
        </p>
      </div>
    </div>

    <!-- 役割ごとに、開ける画面のカードだけを出す（superadmin はすべて） -->
    <h2 class="h5 fw-bold text-secondary mb-3">業務メニュー</h2>
    <div class="row g-3 mb-4">

      <c:if test="${loginAdmin.role == 'superadmin' || loginAdmin.role == 'product'}">
        <div class="col-md-6 col-lg-3">
          <a href="${pageContext.request.contextPath}/admin/products" class="text-decoration-none text-dark">
            <div class="card h-100 border-0 shadow-sm menu-card">
              <div class="card-body">
                <h3 class="h5 fw-bold text-primary mb-2">📦 商品管理</h3>
                <p class="card-text small text-muted mb-0">
                  商品の新規登録・価格変更・公開設定を行います。
                </p>
              </div>
            </div>
          </a>
        </div>
      </c:if>

      <c:if test="${loginAdmin.role == 'superadmin' || loginAdmin.role == 'order'}">
        <div class="col-md-6 col-lg-3">
          <a href="${pageContext.request.contextPath}/admin/orders" class="text-decoration-none text-dark">
            <div class="card h-100 border-0 shadow-sm menu-card">
              <div class="card-body">
                <h3 class="h5 fw-bold text-primary mb-2">🧾 注文管理</h3>
                <p class="card-text small text-muted mb-0">
                  注文一覧の確認や発送ステータスの更新を行います。
                </p>
              </div>
            </div>
          </a>
        </div>
      </c:if>

      <c:if test="${loginAdmin.role == 'superadmin' || loginAdmin.role == 'inventory'}">
        <div class="col-md-6 col-lg-3">
          <a href="${pageContext.request.contextPath}/admin/stock" class="text-decoration-none text-dark">
            <div class="card h-100 border-0 shadow-sm menu-card">
              <div class="card-body">
                <h3 class="h5 fw-bold text-primary mb-2">📊 在庫管理</h3>
                <p class="card-text small text-muted mb-0">
                  現在の在庫数の確認や仕入れ・補充数の登録を行います。
                </p>
              </div>
            </div>
          </a>
        </div>
      </c:if>

      <c:if test="${loginAdmin.role == 'superadmin' || loginAdmin.role == 'review'}">
        <div class="col-md-6 col-lg-3">
          <a href="${pageContext.request.contextPath}/admin/reviews" class="text-decoration-none text-dark">
            <div class="card h-100 border-0 shadow-sm menu-card">
              <div class="card-body">
                <h3 class="h5 fw-bold text-primary mb-2">💬 レビュー管理</h3>
                <p class="card-text small text-muted mb-0">
                  投稿された商品レビューの確認・公開管理を行います。
                </p>
              </div>
            </div>
          </a>
        </div>
      </c:if>

    </div>

    <!-- 売上CSV（superadmin と order だけ） -->
    <c:if test="${loginAdmin.role == 'superadmin' || loginAdmin.role == 'order'}">
      <div class="card border-0 shadow-sm">
        <div class="card-body p-4">
          <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
            <h2 class="h5 fw-bold mb-0">売上CSVダウンロード</h2>
            <span class="badge bg-light text-secondary border">
              ※クリックすると即座に集計CSVがダウンロードされます
            </span>
          </div>
          <div class="d-flex flex-wrap gap-2">
            <a href="${pageContext.request.contextPath}/admin/sales/csv?type=daily" class="btn btn-outline-secondary csv-btn">
              📥 日次売上 CSV
            </a>
            <a href="${pageContext.request.contextPath}/admin/sales/csv?type=monthly" class="btn btn-outline-secondary csv-btn">
              📥 月次売上 CSV
            </a>
            <a href="${pageContext.request.contextPath}/admin/sales/csv?type=category" class="btn btn-outline-secondary csv-btn">
              📥 カテゴリ別売上 CSV
            </a>
            <a href="${pageContext.request.contextPath}/admin/sales/csv?type=product" class="btn btn-outline-secondary csv-btn">
              📥 商品別売上 CSV
            </a>
          </div>
        </div>
      </div>
    </c:if>

  </div>

</body>
</html>
