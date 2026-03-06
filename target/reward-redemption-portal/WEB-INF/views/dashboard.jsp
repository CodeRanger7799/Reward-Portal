<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Dashboard – Reward Redemption Portal" scope="request"/>
<c:set var="currentPage" value="dashboard" scope="request"/>
<%-- Auto-refresh every 10 seconds so balance updates after a bank API push (Req 3.2) --%>
<c:set var="autoRefresh" value="${true}" scope="request"/>
<%@ include file="header.jsp" %>

    <%-- Welcome greeting --%>
    <h2 class="page-title">
        Welcome back, <s:property value="user.username"/>
    </h2>

    <%-- ── Balance Card (Req 3.1, 3.3) ──────────────────────────────────── --%>
    <div class="balance-card" role="region" aria-label="Reward Points Balance">
        <p class="balance-label">Your Reward Points Balance</p>
        <p class="balance-amount" aria-live="polite">
            <s:property value="rewardPointsBalance.intValue()"/>
            <span style="font-size:1.25rem; font-weight:400; color:rgba(255,255,255,0.85);"> Points</span>
        </p>
        <p class="balance-updated">
            Last updated: <s:property value="lastUpdated"/>
        </p>
    </div>

    <%-- ── Browse by Category (Req 4.1, 4.4) ────────────────────────────── --%>
    <div class="card mb-3" role="region" aria-label="Browse by Category">
        <h3 class="card-title">Browse by Category</h3>
        <div class="card-grid">

            <c:forEach var="cat" items="${categories}">
                <%-- Pick an emoji based on category name --%>
                <c:set var="catIcon" value="🎁"/>
                <c:if test="${fn:containsIgnoreCase(cat.name, 'shopping') or fn:containsIgnoreCase(cat.name, 'voucher')}">
                    <c:set var="catIcon" value="🛍️"/>
                </c:if>
                <c:if test="${fn:containsIgnoreCase(cat.name, 'lifestyle') or fn:containsIgnoreCase(cat.name, 'dining') or fn:containsIgnoreCase(cat.name, 'travel')}">
                    <c:set var="catIcon" value="🌿"/>
                </c:if>
                <c:if test="${fn:containsIgnoreCase(cat.name, 'electronic') or fn:containsIgnoreCase(cat.name, 'gadget') or fn:containsIgnoreCase(cat.name, 'tech')}">
                    <c:set var="catIcon" value="💻"/>
                </c:if>

                <div class="item-card">
                    <div style="height:80px; background:#e8f0fe; display:flex; align-items:center;
                                justify-content:center; font-size:2rem;" aria-hidden="true">
                        <c:out value="${catIcon}"/>
                    </div>
                    <div class="item-card-body">
                        <p class="item-card-name"><c:out value="${cat.name}"/></p>
                        <c:if test="${not empty cat.description}">
                            <p class="text-muted" style="font-size:0.85rem;"><c:out value="${cat.description}"/></p>
                        </c:if>
                        <a href="${pageContext.request.contextPath}/catalog?categoryId=${cat.id}"
                           class="btn btn-primary btn-sm mt-2">
                            Browse
                        </a>
                    </div>
                </div>
            </c:forEach>

            <c:if test="${empty categories}">
                <p class="text-muted">No categories available at this time.</p>
            </c:if>

        </div>
    </div>

    <%-- ── Recent Redemptions (Req 7.4) ──────────────────────────────────── --%>
    <div class="card" role="region" aria-label="Recent Redemptions">
        <div class="d-flex justify-between align-center mb-2">
            <h3 class="card-title" style="margin-bottom:0; border-bottom:none;">Recent Redemptions</h3>
            <a href="${pageContext.request.contextPath}/history" class="btn btn-secondary btn-sm">
                View All History →
            </a>
        </div>

        <s:if test="recentRedemptions.isEmpty()">
            <div class="alert alert-info" style="margin-top:1rem; margin-bottom:0;">
                No redemptions yet. <a href="${pageContext.request.contextPath}/catalog">Browse the catalog</a>
                to start redeeming your points.
            </div>
        </s:if>
        <s:else>
            <div class="table-wrapper" style="margin-top:0.75rem;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Item</th>
                            <th style="text-align:right;">Points</th>
                            <th>Transaction ID</th>
                        </tr>
                    </thead>
                    <tbody>
                        <s:iterator value="recentRedemptions" var="r">
                            <tr>
                                <td style="white-space:nowrap; color:#6c757d; font-size:0.85rem;">
                                    <s:property value="#r.redeemedAt"/>
                                </td>
                                <td style="font-weight:700; font-size:0.9rem;">
                                    <s:property value="#r.item.name"/>
                                </td>
                                <td style="text-align:right; color:#DC3545; font-weight:700; font-size:0.9rem;">
                                    − <s:property value="#r.pointsDeducted.intValue()"/> pts
                                </td>
                                <td>
                                    <span class="mono" style="font-size:0.8rem; color:#495057;">
                                        <s:property value="#r.transactionId"/>
                                    </span>
                                </td>
                            </tr>
                        </s:iterator>
                    </tbody>
                </table>
            </div>
        </s:else>
    </div>

<%@ include file="footer.jsp" %>
