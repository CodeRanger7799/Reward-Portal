<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Catalog – Reward Redemption Portal" scope="request"/>
<c:set var="currentPage" value="catalog" scope="request"/>
<%@ include file="header.jsp" %>

    <%-- ── Top bar: points balance ──────────────────────────────────────── --%>
    <div class="d-flex justify-between align-center mb-3">
        <h2 class="page-title" style="margin-bottom:0;">Catalog</h2>
        <span class="points-badge" style="font-size:0.95rem; padding:0.4rem 1rem;"
              title="Your current reward points balance">
            <s:property value="user.rewardPoints.intValue()"/> pts
        </span>
    </div>

    <%-- ── Two-column layout: sidebar + main grid ─────────────────────── --%>
    <div style="display:flex; gap:1.5rem; align-items:flex-start;">

        <%-- ── Left sidebar: category navigation ─────────────────────── --%>
        <nav aria-label="Category navigation"
             style="width:200px; flex-shrink:0; background:#fff; border:1px solid #DEE2E6;
                    border-radius:6px; overflow:hidden; box-shadow:0 1px 3px rgba(0,0,0,0.06);">
            <p style="font-size:0.8rem; font-weight:700; text-transform:uppercase;
                      letter-spacing:0.05em; color:#0066CC; padding:0.85rem 1rem 0.6rem;
                      border-bottom:2px solid #DEE2E6; margin:0;">
                Categories
            </p>
            <ul style="list-style:none; margin:0; padding:0;">
                <s:iterator value="categories" var="cat">
                    <li>
                        <s:url var="catUrl" action="catalog">
                            <s:param name="categoryId"><s:property value="#cat.id"/></s:param>
                        </s:url>
                        <s:if test="#cat.id == selectedCategoryId">
                            <s:a href="%{catUrl}" cssClass="catalog-cat-active"
                                 style="display:block; padding:0.65rem calc(1rem - 3px); font-size:0.9rem;
                                        border-bottom:1px solid #DEE2E6; text-decoration:none;">
                                <s:property value="#cat.name"/>
                            </s:a>
                        </s:if>
                        <s:else>
                            <s:a href="%{catUrl}" cssClass="catalog-cat-link"
                                 style="display:block; padding:0.65rem 1rem; font-size:0.9rem;
                                        border-bottom:1px solid #DEE2E6; color:#212529;
                                        text-decoration:none; transition:background-color 0.15s;">
                                <s:property value="#cat.name"/>
                            </s:a>
                        </s:else>
                    </li>
                </s:iterator>
                <c:if test="${empty categories}">
                    <li style="padding:0.75rem 1rem; font-size:0.85rem; color:#6c757d;">
                        No categories available.
                    </li>
                </c:if>
            </ul>
        </nav>

        <%-- ── Main content: item grid ────────────────────────────────── --%>
        <div style="flex:1; min-width:0;">
            <div class="card" style="padding:1.25rem;">

                <%-- Category heading --%>
                <s:iterator value="categories" var="cat">
                    <s:if test="#cat.id == selectedCategoryId">
                        <h3 class="card-title"><s:property value="#cat.name"/></h3>
                    </s:if>
                </s:iterator>

                <%-- Item grid or empty state --%>
                <s:if test="items.isEmpty()">
                    <div class="alert alert-info" style="margin-top:0.5rem; margin-bottom:0;">
                        No items available in this category yet.
                        <a href="${pageContext.request.contextPath}/catalog">Browse all categories</a>.
                    </div>
                </s:if>
                <s:else>
                    <div class="card-grid" style="grid-template-columns: repeat(3, 1fr);">
                        <s:iterator value="items" var="item">
                            <div class="item-card">

                                <%-- Image or placeholder --%>
                                <s:if test="#item.imageUrl != null && #item.imageUrl != ''">
                                    <img src="<s:property value='#item.imageUrl'/>"
                                         alt="<s:property value='#item.name'/>"
                                         style="width:100%; height:140px; object-fit:cover;"/>
                                </s:if>
                                <s:else>
                                    <%-- Placeholder with category emoji derived from item.category.name --%>
                                    <div style="height:140px; background:#e8f0fe; display:flex;
                                                align-items:center; justify-content:center;
                                                font-size:3rem;" aria-hidden="true">
                                        <s:if test="#item.category.name.toLowerCase().contains('shopping')">🛍️</s:if>
                                        <s:elseif test="#item.category.name.toLowerCase().contains('lifestyle')">🌿</s:elseif>
                                        <s:elseif test="#item.category.name.toLowerCase().contains('electronics')">💻</s:elseif>
                                        <s:else>🎁</s:else>
                                    </div>
                                </s:else>

                                <div class="item-card-body">
                                    <p class="item-card-name">
                                        <s:property value="#item.name"/>
                                    </p>
                                    <p class="item-card-points">
                                        <s:property value="#item.pointsRequired.intValue()"/> pts
                                    </p>
                                    <s:url var="itemUrl" action="item">
                                        <s:param name="itemId"><s:property value="#item.id"/></s:param>
                                    </s:url>
                                    <s:a href="%{itemUrl}" cssClass="btn btn-primary btn-sm"
                                         style="margin-top:auto; text-align:center;">
                                        View
                                    </s:a>
                                </div>

                            </div>
                        </s:iterator>
                    </div>
                </s:else>

            </div>
        </div>
        <%-- end main content --%>

    </div>
    <%-- end two-column layout --%>

<%-- Inline styles for sidebar active/hover states --%>
<style>
    .catalog-cat-link:hover { background-color: #f0f6ff; }
    .catalog-cat-active {
        background-color: #e8f0fe;
        color: #0066CC !important;
        font-weight: 700;
        border-left: 3px solid #0066CC;
        padding-left: calc(1rem - 3px) !important;
    }
</style>

<%@ include file="footer.jsp" %>
