<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">

<title>商品詳細</title>

<link
    href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
    rel="stylesheet">

<style>

body{
    background:#f5f7fa;
}

/* 商品画像 */
.product-image-card{
    background:#fff;
    border-radius:12px;
    box-shadow:0 2px 10px rgba(0,0,0,.08);
}

.product-image{
    width:100%;
    height:500px;
    object-fit:contain;
    padding:20px;
}

/* 商品情報 */
.product-info-card{
    background:#fff;
    border-radius:12px;
    box-shadow:0 2px 10px rgba(0,0,0,.08);
}

/* 価格 */
.product-price{
    color:#dc3545;
    font-size:2rem;
    font-weight:bold;
}

/* 発送情報 */
.shipping-box{
    background:#f8f9fa;
    border:1px solid #dee2e6;
    border-radius:8px;
    padding:12px;
}

/* 商品説明 */
.description-card{
    background:#fff;
    border-radius:12px;
    box-shadow:0 2px 10px rgba(0,0,0,.08);
}

/* レビュー */
.review-card{
    border:none;
    box-shadow:0 1px 6px rgba(0,0,0,.08);
}

/* レビュー投稿フォーム */
.review-form-card{
    background:#fff;
    border-radius:12px;
    box-shadow:0 2px 10px rgba(0,0,0,.08);
}

/* カートボタン */
.cart-btn{
    height:55px;
    font-size:18px;
    font-weight:bold;
}

/* ===== 印刷用スタイル ===== */
@page{
    size:A4;
    margin:15mm;
}

@media print{

    /* 背景色・影を消して白い紙に合わせる */
    body{
        background:#fff;
        font-size:11pt;
    }

    .container{
        max-width:100%;
        margin:0 !important;
        padding:0;
    }

    .product-image-card,
    .product-info-card,
    .description-card,
    .review-card{
        box-shadow:none;
        border:1px solid #ccc;
        border-radius:4px;
    }

    /* 紙の幅でも画像と商品情報を横並びにする */
    .product-row{
        display:flex;
        flex-wrap:nowrap;
    }
    .product-image-col,
    .product-info-col{
        flex:0 0 50%;
        max-width:50%;
    }

    /* 画像が1ページを占領しないように高さを抑える */
    .product-image{
        height:auto;
        max-height:8cm;
        padding:8px;
    }

    .product-info-card h1{
        font-size:18pt;
    }

    .product-price{
        font-size:16pt;
        print-color-adjust:exact;
        -webkit-print-color-adjust:exact;
    }

    .description-card{
        margin-top:1rem !important;
    }

    /* 途中でページが切れないようにする */
    .product-row,
    .description-card,
    .review-card{
        break-inside:avoid;
        page-break-inside:avoid;
    }

    h2{
        break-after:avoid;
        page-break-after:avoid;
    }
}

</style>

</head>

<body>

<div class="container my-5">

    <!-- 印刷時だけ表示するヘッダー -->
    <div class="d-none d-print-block mb-3 pb-2 border-bottom">
        マルシェオンライン 商品情報
    </div>

    <!-- 戻るボタン・印刷ボタン（印刷時は非表示） -->
    <div class="mb-4 d-flex justify-content-between d-print-none">
        <a href="${pageContext.request.contextPath}/products"
           class="btn btn-outline-secondary">
            ← 商品一覧へ戻る
        </a>
        <button type="button"
                class="btn btn-outline-secondary"
                onclick="window.print()">
            このページを印刷
        </button>
    </div>

    <!-- 商品詳細 -->
    <div class="row g-4 product-row">

        <!-- 左：商品画像 -->
        <div class="col-lg-7 product-image-col">

            <div class="product-image-card">

                <c:if test="${not empty product.imagePath}">
                    <img
                        src="${pageContext.request.contextPath}/${product.imagePath}"
                        class="product-image"
                        alt="<c:out value='${product.productName}'/>"
                        onerror="this.style.display='none'">
                </c:if>

            </div>

        </div>

        <!-- 右：商品情報 -->
        <div class="col-lg-5 product-info-col">

            <div class="product-info-card p-4 h-100">

                <h1 class="fw-bold mb-3">
                    <c:out value="${product.productName}" />
                </h1>

                <p class="text-muted mb-4">
                    販売会社：マルシェオンライン
                </p>

                <div class="product-price mb-3">
    			¥<fmt:formatNumber
      			  value="${product.price}"
        		pattern="#,##0" />
				</div>

                <div class="mb-3">
                    在庫：
                    <strong>${product.stockCount}</strong>
                </div>

                <div class="shipping-box mb-4">
                    発送予定日：2～3営業日以内
                </div>

                <!-- カート（印刷時は非表示） -->
                <form action="${pageContext.request.contextPath}/cart"
                      method="post"
                      class="d-print-none">

                    <input type="hidden"
                           name="productId"
                           value="${product.productId}">

                    <input type="hidden"
                           name="quantity"
                           value="1">

                    <button type="submit"
                            class="btn btn-primary w-100 cart-btn">
                        カートに入れる
                    </button>

                </form>
                
                <c:if test="${loggedIn}">
   					<form action="${pageContext.request.contextPath}/favorite" method="post" class="d-print-none mt-2">
       					<input type="hidden" name="csrf_token" value="${sessionScope.csrfToken}">
        				<input type="hidden" name="productId" value="${product.productId}">
        				<button type="submit" class="btn btn-outline-danger w-100">♡ お気に入りに追加</button>
    				</form>
				</c:if>

            </div>

        </div>

    </div>
<c:if test="${not empty favorites}">
    <div class="mt-4 d-print-none">
        <h2 class="h5 fw-bold">💖 お気に入りの商品</h2>
        <div class="d-flex gap-3 overflow-auto pb-2">
            <c:forEach var="f" items="${favorites}">
                <a href="${pageContext.request.contextPath}/products/${f.productId}"
                   class="card text-decoration-none text-dark text-center p-2 flex-shrink-0"
                   style="width:140px;">
                    <c:if test="${not empty f.imagePath}">
                        <img src="${pageContext.request.contextPath}/${f.imagePath}"
                             alt="" style="height:100px; object-fit:contain;">
                    </c:if>
                    <div class="small mt-2"><c:out value="${f.productName}"/></div>
                    <div class="text-danger fw-bold">¥<fmt:formatNumber value="${f.price}" pattern="#,##0"/></div>
                </a>
            </c:forEach>
        </div>
    </div>
</c:if>

<c:if test="${not empty favoriteMessage}">
    <div id="favPopup" class="alert alert-success shadow position-fixed bottom-0 end-0 m-3 d-print-none">
        <c:out value="${favoriteMessage}"/>
    </div>
    <script>setTimeout(() => document.getElementById('favPopup').remove(), 3000);</script>
</c:if>
    <!-- 商品説明 -->
    <div class="description-card p-4 mt-5">

        <h2 class="h4 fw-bold mb-3">
            商品説明
        </h2>

        <p class="mb-0">
            <c:out value="${product.description}" />
        </p>

    </div>

    <!-- レビュー -->
    <div class="mt-5">

        <h2 class="h4 fw-bold mb-3">
            レビュー（${reviews.size()}件）
        </h2>

        <!-- 投稿結果のメッセージ（印刷時は非表示） -->
        <c:if test="${not empty reviewMessage}">
            <div class="alert alert-success d-print-none">
                <c:out value="${reviewMessage}" />
            </div>
        </c:if>
        <c:if test="${not empty reviewError}">
            <div class="alert alert-danger d-print-none">
                <c:out value="${reviewError}" />
            </div>
        </c:if>

        <!-- 投稿フォーム（購入済みで配達完了、かつ未レビューの人だけ／印刷時は非表示） -->
        <div class="d-print-none">
        <c:choose>
            <c:when test="${canReview}">
                <div class="review-form-card p-4 mb-4">

                    <h3 class="h5 fw-bold mb-3">
                        この商品のレビューを書く
                    </h3>

                    <form action="${pageContext.request.contextPath}/reviews"
                          method="post">

                        <input type="hidden"
                               name="productId"
                               value="${product.productId}">

                        <div class="mb-3">
                            <label for="rating" class="form-label">評価</label>
                            <select id="rating"
                                    name="rating"
                                    class="form-select w-auto"
                                    required>
                                <option value="">選んでください</option>
                                <option value="5">5（とても良い）</option>
                                <option value="4">4（良い）</option>
                                <option value="3">3（ふつう）</option>
                                <option value="2">2（あまり良くない）</option>
                                <option value="1">1（悪い）</option>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="comment" class="form-label">コメント（任意・500文字まで）</label>
                            <textarea id="comment"
                                      name="comment"
                                      class="form-control"
                                      rows="4"
                                      maxlength="500"></textarea>
                        </div>

                        <button type="submit" class="btn btn-primary">
                            投稿する
                        </button>

                        <div class="form-text mt-2">
                            投稿したレビューは、承認されたあとに公開されます。
                        </div>

                    </form>

                </div>
            </c:when>
            <c:when test="${not loggedIn}">
                <div class="alert alert-light border">
                    レビューを書くには
                    <a href="${pageContext.request.contextPath}/login">ログイン</a>
                    してください。
                </div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-light border">
                    レビューは、この商品を購入して配達が完了したあとに書けます。
                </div>
            </c:otherwise>
        </c:choose>
        </div>

        <!-- レビュー一覧 -->
        <c:if test="${empty reviews}">
            <div class="alert alert-light border">
                まだレビューはありません。
            </div>
        </c:if>

        <c:forEach var="r" items="${reviews}">
            <div class="card review-card mb-3">

                <div class="card-body">

                    <div class="small text-muted mb-2">

                        <c:out value="${r.userName}" />
                        さん

                        ｜ 評価：${r.rating}/5

                    </div>

                    <c:if test="${not empty r.comment}">
                        <div>
                            <c:out value="${r.comment}" />
                        </div>
                    </c:if>

                </div>

            </div>
        </c:forEach>

    </div>

</div>

</body>
</html>
