<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>管理ダッシュボード - Marche Online</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <style>
    body { background-color: #f4f6f9; color: #212529; }
    .menu-card { transition: transform 0.15s ease, box-shadow 0.15s ease; border-top: 4px solid #0d6efd; }
    .menu-card:hover { transform: translateY(-3px); box-shadow: 0 .5rem 1rem rgba(0, 0, 0, .1) !important; }
    .summary-card { border-left: 5px solid #198754; }
    .summary-card.yesterday { border-left-color: #fd7e14; }
    .summary-card.month { border-left-color: #0d6efd; }
    .table-scroll { max-height: 360px; overflow-y: auto; }
  </style>
  <link href="${pageContext.request.contextPath}/css/admin.css" rel="stylesheet">

  <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>

  <nav class="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
    <div class="container">
      <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/admin/top">Marche Online 管理画面</a>
      <div class="d-flex align-items-center gap-3 ms-auto">
        <span class="text-light small d-none d-sm-inline">
          <c:out value="${loginAdmin.name}"/> さん
          <span class="badge bg-secondary ms-1"><c:out value="${loginAdmin.role}"/></span>
        </span>
        <a href="${pageContext.request.contextPath}/index" class="btn btn-outline-light btn-sm">ショップ画面へ</a>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger btn-sm">ログアウト</a>
      </div>
    </div>
  </nav>

  <div class="container py-4">
    <div class="card border-0 shadow-sm mb-4">
      <div class="card-body p-4">
        <h1 class="h3 fw-bold mb-1">管理ダッシュボード</h1>
        <p class="text-muted mb-0">ようこそ、<strong><c:out value="${loginAdmin.name}"/></strong> さん（権限：<c:out value="${loginAdmin.role}"/>）</p>
      </div>
    </div>

    <h2 class="h5 fw-bold text-secondary mb-3">業務メニュー</h2>
    <div class="row g-3 mb-4">
      <c:if test="${loginAdmin.role == 'superadmin' || loginAdmin.role == 'product'}">
        <div class="col-md-6 col-lg-3">
          <a href="${pageContext.request.contextPath}/admin/products" class="text-decoration-none text-dark">
            <div class="card h-100 border-0 shadow-sm menu-card">
              <div class="card-body">
                <h3 class="h5 fw-bold text-primary mb-2">📦 商品管理</h3>
                <p class="card-text small text-muted mb-0">商品の新規登録・価格変更・公開設定を行います。</p>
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
                <p class="card-text small text-muted mb-0">注文一覧の確認や発送ステータスの更新を行います。</p>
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
                <p class="card-text small text-muted mb-0">現在の在庫数の確認や仕入れ・補充数の登録を行います。</p>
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
                <p class="card-text small text-muted mb-0">投稿された商品レビューの確認・公開管理を行います。</p>
              </div>
            </div>
          </a>
        </div>
      </c:if>
    </div>

    <c:if test="${loginAdmin.role == 'superadmin' || loginAdmin.role == 'order'}">
      <h2 class="h5 fw-bold text-secondary mb-3">売上サマリー・CSV出力</h2>
      <c:if test="${not empty salesError}">
        <div class="alert alert-danger"><c:out value="${salesError}"/></div>
      </c:if>

      <!-- サマリー：昨日（前日比つき）・本日・今月 -->
      <div class="row g-3 mb-4">
        <div class="col-md-4">
          <div class="card h-100 border-0 shadow-sm summary-card yesterday">
            <div class="card-body">
              <div class="text-muted small fw-bold mb-1">
                昨日の売上（<c:out value="${yesterdayLabel}"/>・注文件数：${yesterdayOrders}件）
              </div>
              <div class="h3 fw-bold mb-1">&yen;<fmt:formatNumber value="${yesterdayAmount}" pattern="#,##0"/></div>
              <div class="small">
                前日比：
                <c:choose>
                  <c:when test="${empty yesterdayDiffRate}">
                    <span class="text-muted">比較データなし</span>
                  </c:when>
                  <c:when test="${yesterdayDiffRate >= 0}">
                    <span class="text-success fw-bold">▲ <fmt:formatNumber value="${yesterdayDiffRate}" pattern="0.0"/>%</span>
                  </c:when>
                  <c:otherwise>
                    <span class="text-danger fw-bold">▼ <fmt:formatNumber value="${-yesterdayDiffRate}" pattern="0.0"/>%</span>
                  </c:otherwise>
                </c:choose>
                <span class="text-muted">（一昨日 &yen;<fmt:formatNumber value="${dayBeforeAmount}" pattern="#,##0"/>）</span>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card h-100 border-0 shadow-sm summary-card">
            <div class="card-body">
              <div class="text-muted small fw-bold mb-1">本日の売上・途中経過（注文件数：${todayOrders}件）</div>
              <div class="h3 fw-bold text-success mb-0">&yen;<fmt:formatNumber value="${todayAmount}" pattern="#,##0"/></div>
            </div>
          </div>
        </div>
        <div class="col-md-4">
          <div class="card h-100 border-0 shadow-sm summary-card month">
            <div class="card-body">
              <div class="text-muted small fw-bold mb-1">今月の売上金額（注文件数：${monthOrders}件）</div>
              <div class="h3 fw-bold text-primary mb-0">&yen;<fmt:formatNumber value="${monthAmount}" pattern="#,##0"/></div>
            </div>
          </div>
        </div>
      </div>

      <!-- CSVのリンク（期間をパラメータとして引き継ぐ） -->
      <c:url var="dailyCsvUrl" value="/admin/sales/csv">
        <c:param name="type" value="daily"/><c:param name="from" value="${from}"/><c:param name="to" value="${to}"/>
      </c:url>
      <c:url var="monthlyCsvUrl" value="/admin/sales/csv">
        <c:param name="type" value="monthly"/><c:param name="from" value="${from}"/><c:param name="to" value="${to}"/>
      </c:url>
      <c:url var="categoryCsvUrl" value="/admin/sales/csv">
        <c:param name="type" value="category"/><c:param name="from" value="${from}"/><c:param name="to" value="${to}"/>
      </c:url>
      <c:url var="productCsvUrl" value="/admin/sales/csv">
        <c:param name="type" value="product"/><c:param name="from" value="${from}"/><c:param name="to" value="${to}"/>
      </c:url>

      <div class="card border-0 shadow-sm">
        <!-- 期間指定 -->
        <div class="card-body border-bottom pb-3">
          <form method="get" action="${pageContext.request.contextPath}/admin/top" class="row g-2 align-items-end">
            <div class="col-auto">
              <label for="from" class="form-label small fw-bold mb-1">開始日</label>
              <input type="date" id="from" name="from" class="form-control form-control-sm" value="<c:out value='${from}'/>" required>
            </div>
            <div class="col-auto">
              <label for="to" class="form-label small fw-bold mb-1">終了日</label>
              <input type="date" id="to" name="to" class="form-control form-control-sm" value="<c:out value='${to}'/>" required>
            </div>
            <div class="col-auto">
              <button type="submit" class="btn btn-primary btn-sm">この期間で表示</button>
              <a href="${pageContext.request.contextPath}/admin/top" class="btn btn-outline-secondary btn-sm">直近30日に戻す</a>
            </div>
          </form>
          <div class="small text-muted mt-2">
            対象期間：<c:out value="${from}"/> 〜 <c:out value="${to}"/>（下の表とCSVに反映されます）
          </div>
        </div>

        <div class="card-header bg-white pt-3 pb-0 border-bottom-0">
          <ul class="nav nav-tabs" id="salesTab" role="tablist">
            <li class="nav-item" role="presentation"><button class="nav-link active fw-bold" id="daily-tab" data-bs-toggle="tab" data-bs-target="#daily-pane" type="button" role="tab">日次売上</button></li>
            <li class="nav-item" role="presentation"><button class="nav-link fw-bold" id="monthly-tab" data-bs-toggle="tab" data-bs-target="#monthly-pane" type="button" role="tab">月次売上</button></li>
            <li class="nav-item" role="presentation"><button class="nav-link fw-bold" id="category-tab" data-bs-toggle="tab" data-bs-target="#category-pane" type="button" role="tab">カテゴリ別売上</button></li>
            <li class="nav-item" role="presentation"><button class="nav-link fw-bold" id="product-tab" data-bs-toggle="tab" data-bs-target="#product-pane" type="button" role="tab">商品別売上</button></li>
            <li class="nav-item" role="presentation"><button class="nav-link fw-bold"id="graph-tab"data-bs-toggle="tab"data-bs-target="#graph-pane"type="button"role="tab">グラフ分析</button></li>
          </ul>
        </div>
        <div class="card-body p-4">
          <div class="tab-content" id="salesTabContent">
            <div class="tab-pane fade show active" id="daily-pane" role="tabpanel">
              <div class="d-flex justify-content-between align-items-center mb-3">
                <span class="text-muted small">日ごとの注文件数・売上合計のプレビュー</span>
                <a href="${dailyCsvUrl}" class="btn btn-success btn-sm fw-bold">📥 日次売上 CSVダウンロード</a>
              </div>
              <div class="table-responsive table-scroll">
                <table class="table table-hover align-middle mb-0">
                  <thead class="table-light sticky-top"><tr><th>日付</th><th class="text-end">注文件数</th><th class="text-end">売上金額</th></tr></thead>
                  <tbody>
                    <c:forEach var="s" items="${dailySales}">
                      <tr><td><c:out value="${s.label}"/></td><td class="text-end">${s.orderCount} 件</td><td class="text-end fw-bold">&yen;<fmt:formatNumber value="${s.totalSales}" pattern="#,##0"/></td></tr>
                    </c:forEach>
                    <c:if test="${empty dailySales}"><tr><td colspan="3" class="text-center text-muted py-4">この期間のデータはありません</td></tr></c:if>
                  </tbody>
                </table>
              </div>
            </div>
            <div class="tab-pane fade" id="monthly-pane" role="tabpanel">
              <div class="d-flex justify-content-between align-items-center mb-3">
                <span class="text-muted small">月ごとの注文件数・売上合計のプレビュー</span>
                <a href="${monthlyCsvUrl}" class="btn btn-success btn-sm fw-bold">📥 月次売上 CSVダウンロード</a>
              </div>
              <div class="table-responsive table-scroll">
                <table class="table table-hover align-middle mb-0">
                  <thead class="table-light sticky-top"><tr><th>年月</th><th class="text-end">注文件数</th><th class="text-end">売上金額</th></tr></thead>
                  <tbody>
                    <c:forEach var="s" items="${monthlySales}">
                      <tr><td><c:out value="${s.label}"/></td><td class="text-end">${s.orderCount} 件</td><td class="text-end fw-bold">&yen;<fmt:formatNumber value="${s.totalSales}" pattern="#,##0"/></td></tr>
                    </c:forEach>
                    <c:if test="${empty monthlySales}"><tr><td colspan="3" class="text-center text-muted py-4">この期間のデータはありません</td></tr></c:if>
                  </tbody>
                </table>
              </div>
            </div>

            <div class="tab-pane fade" id="category-pane" role="tabpanel">
              <div class="d-flex justify-content-between align-items-center mb-3">
                <span class="text-muted small">商品カテゴリ別の販売実績プレビュー</span>
                <a href="${categoryCsvUrl}" class="btn btn-success btn-sm fw-bold">📥 カテゴリ別売上 CSVダウンロード</a>
              </div>
              <div class="table-responsive table-scroll">
                <table class="table table-hover align-middle mb-0">
                  <thead class="table-light sticky-top"><tr><th>カテゴリ</th><th class="text-end">注文件数</th><th class="text-end">販売数量</th><th class="text-end">売上金額</th></tr></thead>
                  <tbody>
                    <c:forEach var="s" items="${categorySales}">
                      <tr><td><c:out value="${s.label}"/></td><td class="text-end">${s.orderCount} 件</td><td class="text-end">${s.totalQty} 個</td><td class="text-end fw-bold">&yen;<fmt:formatNumber value="${s.totalSales}" pattern="#,##0"/></td></tr>
                    </c:forEach>
                    <c:if test="${empty categorySales}"><tr><td colspan="4" class="text-center text-muted py-4">この期間のデータはありません</td></tr></c:if>
                  </tbody>
                </table>
              </div>
            </div>

            <div class="tab-pane fade" id="product-pane" role="tabpanel">
              <div class="d-flex justify-content-between align-items-center mb-3">
                <span class="text-muted small">商品ごとの販売実績プレビュー</span>
                <a href="${productCsvUrl}" class="btn btn-success btn-sm fw-bold">📥 商品別売上 CSVダウンロード</a>
              </div>
              <div class="table-responsive table-scroll">
                <table class="table table-hover align-middle mb-0">
                  <thead class="table-light sticky-top"><tr><th>商品名</th><th class="text-end">注文件数</th><th class="text-end">販売数量</th><th class="text-end">売上金額</th></tr></thead>
                  <tbody>
                    <c:forEach var="s" items="${productSales}">
                      <tr><td><c:out value="${s.label}"/></td><td class="text-end">${s.orderCount} 件</td><td class="text-end">${s.totalQty} 個</td><td class="text-end fw-bold">&yen;<fmt:formatNumber value="${s.totalSales}" pattern="#,##0"/></td></tr>
                    </c:forEach>
                    <c:if test="${empty productSales}"><tr><td colspan="4" class="text-center text-muted py-4">この期間のデータはありません</td></tr></c:if>
                  </tbody>
                </table>
              </div>
            </div>

            <div class="tab-pane fade" id="graph-pane" role="tabpanel">
              <div class="card border-0 shadow-sm">
              <div class="card-body">

            <h5 class="fw-bold mb-3">グラフ分析</h5>

            <select id="graphType" class="form-select mb-3">
                <option value="daily">日次売上グラフ</option>
                <option value="monthly">月次売上グラフ</option>
                <option value="category">カテゴリ別売上グラフ</option>
                <option value="product">商品別売上グラフ</option>
            </select>

            <canvas id="analysisChart"></canvas>

        </div>
    </div>

</div>

          </div>
        </div>
      </div>
    </c:if>
  </div>
  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>

const monthlyLabels = [
<c:forEach var="s" items="${monthlySales}">
    '${s.label}',
</c:forEach>
];

const monthlyData = [
<c:forEach var="s" items="${monthlySales}">
    ${s.totalSales},
</c:forEach>
];

const ctx = document.getElementById('analysisChart');

if(ctx){

    new Chart(ctx, {
        type: 'bar',

        data: {
            labels: monthlyLabels,

            datasets: [{
                label: '月次売上',

                data: monthlyData,

                backgroundColor: '#0d6efd'
            }]
        },

        options: {
            responsive: true,

            plugins: {
                title: {
                    display: true,
                    text: '月次売上グラフ'
                }
            }
        }
    });
}

</script>

</body>
</html>
