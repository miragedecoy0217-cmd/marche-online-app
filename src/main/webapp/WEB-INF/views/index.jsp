            <c:choose>
                <c:when test="${not empty loginAdmin}">
                    <span class="text-dark small fw-bold"><c:out value="${loginAdmin.name}"/> さん</span>
                    <a class="btn btn-outline-primary btn-sm" href="${ctx}/admin/top">管理画面</a>
                    <a class="btn btn-outline-primary btn-sm" href="${ctx}/logout">ログアウト</a>
                </c:when>
                <c:when test="${not empty loginUser}">
                    <span class="text-dark small fw-bold"><c:out value="${loginUser.name}"/> さん</span>
                    <a class="btn btn-outline-primary btn-sm" href="${ctx}/logout">ログアウト</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-outline-primary btn-sm" href="${ctx}/login">ログイン</a>
                    <a class="btn btn-accent btn-sm" href="${ctx}/register">新規登録</a>
                </c:otherwise>
            </c:choose>