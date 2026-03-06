<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Redemption History – Reward Redemption Portal" scope="request"/>
<c:set var="currentPage" value="history" scope="request"/>
<%@ include file="header.jsp" %>

    <div class="d-flex justify-between align-center mb-3">
        <h2 class="page-title" style="margin-bottom:0;">Redemption History</h2>
        <span class="points-badge" style="font-size:0.95rem; padding:0.4rem 1rem;">
            <s:property value="user.rewardPoints.intValue()"/> pts
        </span>
    </div>

    <div class="card">

        <s:if test="redemptions.isEmpty()">
            <div class="alert alert-info" style="margin:0;">
                No redemptions yet.
                <a href="${pageContext.request.contextPath}/catalog">Browse the catalog</a>
                to start redeeming your points.
            </div>
        </s:if>
        <s:else>
            <%-- Summary line --%>
            <p class="text-muted" style="font-size:0.85rem; margin-bottom:1rem;">
                Showing
                <s:property value="(currentPage - 1) * pageSize + 1"/>–<s:property value="(currentPage - 1) * pageSize + redemptions.size()"/>
                of <s:property value="totalCount"/> redemption<s:if test="totalCount != 1">s</s:if>
            </p>

            <%-- Table --%>
            <div class="table-wrapper">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Date &amp; Time</th>
                            <th>Item</th>
                            <th>Category</th>
                            <th style="text-align:right;">Points Deducted</th>
                            <th>Transaction ID</th>
                        </tr>
                    </thead>
                    <tbody>
                        <s:iterator value="redemptions" var="r">
                            <tr>
                                <td style="white-space:nowrap; color:#6c757d; font-size:0.9rem;">
                                    <s:property value="#r.redeemedAt"/>
                                </td>
                                <td style="font-weight:700;">
                                    <s:property value="#r.item.name"/>
                                </td>
                                <td style="color:#6c757d; font-size:0.9rem;">
                                    <s:property value="#r.item.category.name"/>
                                </td>
                                <td style="text-align:right; color:#DC3545; font-weight:700;">
                                    − <s:property value="#r.pointsDeducted.intValue()"/> pts
                                </td>
                                <td>
                                    <span class="mono" style="font-size:0.85rem; color:#495057;">
                                        <s:property value="#r.transactionId"/>
                                    </span>
                                </td>
                            </tr>
                        </s:iterator>
                    </tbody>
                </table>
            </div>

            <%-- Pagination --%>
            <s:if test="totalPages > 1">
                <div class="pagination" style="margin-top:1.25rem;">

                    <%-- Previous --%>
                    <s:if test="currentPage > 1">
                        <s:url var="prevUrl" action="history">
                            <s:param name="page"><s:property value="currentPage - 1"/></s:param>
                        </s:url>
                        <s:a href="%{prevUrl}" aria-label="Previous page">‹ Prev</s:a>
                    </s:if>
                    <s:else>
                        <span style="opacity:0.4; cursor:not-allowed;">‹ Prev</span>
                    </s:else>

                    <%-- Page numbers (show up to 5 around current) --%>
                    <s:iterator begin="1" end="%{totalPages}" var="p">
                        <s:if test="#p == currentPage">
                            <span class="current" aria-current="page"><s:property value="#p"/></span>
                        </s:if>
                        <s:else>
                            <s:url var="pageUrl" action="history">
                                <s:param name="page"><s:property value="#p"/></s:param>
                            </s:url>
                            <s:a href="%{pageUrl}"><s:property value="#p"/></s:a>
                        </s:else>
                    </s:iterator>

                    <%-- Next --%>
                    <s:if test="currentPage < totalPages">
                        <s:url var="nextUrl" action="history">
                            <s:param name="page"><s:property value="currentPage + 1"/></s:param>
                        </s:url>
                        <s:a href="%{nextUrl}" aria-label="Next page">Next ›</s:a>
                    </s:if>
                    <s:else>
                        <span style="opacity:0.4; cursor:not-allowed;">Next ›</span>
                    </s:else>

                </div>
            </s:if>

        </s:else>

    </div>

<%@ include file="footer.jsp" %>
