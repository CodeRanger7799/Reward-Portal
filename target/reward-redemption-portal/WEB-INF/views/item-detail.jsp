<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Item Details – Reward Redemption Portal" scope="request"/>
<c:set var="currentPage" value="catalog" scope="request"/>
<%@ include file="header.jsp" %>

    <%-- Breadcrumb --%>
    <nav aria-label="Breadcrumb" style="margin-bottom:1.25rem; font-size:0.9rem; color:#6c757d;">
        <a href="${pageContext.request.contextPath}/catalog">Catalog</a>
        <span aria-hidden="true" style="margin:0 0.4rem;">›</span>
        <s:property value="item.category.name"/>
        <span aria-hidden="true" style="margin:0 0.4rem;">›</span>
        <span aria-current="page"><s:property value="item.name"/></span>
    </nav>

    <%-- ── Two-column detail layout ──────────────────────────────────────── --%>
    <div style="display:flex; gap:2rem; align-items:flex-start; flex-wrap:wrap;">

        <%-- Left: item image --%>
        <div style="flex:0 0 360px; max-width:100%;">
            <s:if test="item.imageUrl != null && item.imageUrl != ''">
                <img src="<s:property value='item.imageUrl'/>"
                     alt="<s:property value='item.name'/>"
                     style="width:100%; border-radius:8px; border:1px solid #DEE2E6;
                            box-shadow:0 2px 8px rgba(0,0,0,0.08);"/>
            </s:if>
            <s:else>
                <div style="width:100%; height:260px; background:#e8f0fe; border-radius:8px;
                            display:flex; align-items:center; justify-content:center;
                            font-size:5rem; border:1px solid #DEE2E6;" aria-hidden="true">🎁</div>
            </s:else>
        </div>

        <%-- Right: item info + redemption panel --%>
        <div style="flex:1; min-width:280px;">

            <%-- Category tag --%>
            <span style="display:inline-block; background:#e8f0fe; color:#0066CC;
                         font-size:0.78rem; font-weight:700; text-transform:uppercase;
                         letter-spacing:0.05em; padding:0.2rem 0.6rem; border-radius:20px;
                         margin-bottom:0.75rem;">
                <s:property value="item.category.name"/>
            </span>

            <%-- Item name --%>
            <h2 style="font-size:1.6rem; margin-bottom:1rem;">
                <s:property value="item.name"/>
            </h2>

            <%-- Description --%>
            <p style="color:#495057; line-height:1.7; margin-bottom:1.5rem;">
                <s:property value="item.description"/>
            </p>

            <%-- Points summary box --%>
            <div class="card" style="padding:1.25rem; margin-bottom:1.25rem;">
                <div style="display:flex; justify-content:space-between; align-items:center;
                            margin-bottom:0.75rem; padding-bottom:0.75rem;
                            border-bottom:1px solid #DEE2E6;">
                    <span style="font-size:0.9rem; color:#6c757d;">Points required</span>
                    <span style="font-size:1.4rem; font-weight:700; color:#0066CC;">
                        <s:property value="item.pointsRequired.intValue()"/> pts
                    </span>
                </div>
                <div style="display:flex; justify-content:space-between; align-items:center;
                            margin-bottom:0.75rem; padding-bottom:0.75rem;
                            border-bottom:1px solid #DEE2E6;">
                    <span style="font-size:0.9rem; color:#6c757d;">Your balance</span>
                    <span style="font-size:1.1rem; font-weight:700; color:#212529;">
                        <s:property value="user.rewardPoints.intValue()"/> pts
                    </span>
                </div>

                <%-- Points difference row --%>
                <s:if test="canRedeem">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <span style="font-size:0.9rem; color:#6c757d;">After redemption</span>
                        <span style="font-size:1rem; font-weight:700; color:#28A745;">
                            <%-- balance - pointsRequired = negative of pointsDifference --%>
                            <s:property value="(user.rewardPoints.subtract(item.pointsRequired)).intValue()"/> pts remaining
                        </span>
                    </div>
                </s:if>
                <s:else>
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <span style="font-size:0.9rem; color:#6c757d;">Points needed</span>
                        <span style="font-size:1rem; font-weight:700; color:#DC3545;">
                            <s:property value="pointsDifference.intValue()"/> more pts needed
                        </span>
                    </div>
                </s:else>
            </div>

            <%-- Redeem button or insufficient points message --%>
            <s:if test="canRedeem">
                <form action="${pageContext.request.contextPath}/redeemConfirm" method="get"
                      style="margin-bottom:0.75rem;">
                    <input type="hidden" name="itemId" value="<s:property value='item.id'/>"/>
                    <button type="submit" class="btn btn-success btn-lg btn-block"
                            aria-label="Redeem <s:property value='item.name'/> for <s:property value='item.pointsRequired.intValue()'/> points">
                        Redeem Now
                    </button>
                </form>
            </s:if>
            <s:else>
                <button type="button" class="btn btn-success btn-lg btn-block"
                        disabled aria-disabled="true"
                        title="You need <s:property value='pointsDifference.intValue()'/> more points to redeem this item">
                    Insufficient Points
                </button>
                <p class="text-danger" style="font-size:0.85rem; margin-top:0.5rem; text-align:center;">
                    You need <s:property value="pointsDifference.intValue()"/> more points to redeem this item.
                </p>
            </s:else>

            <%-- Back to catalog link --%>
            <div style="margin-top:1rem; text-align:center;">
                <s:url var="backUrl" action="catalog">
                    <s:param name="categoryId"><s:property value="item.category.id"/></s:param>
                </s:url>
                <s:a href="%{backUrl}" style="font-size:0.9rem; color:#6c757d;">
                    ← Back to <s:property value="item.category.name"/>
                </s:a>
            </div>

        </div>
        <%-- end right column --%>

    </div>
    <%-- end two-column layout --%>

<%@ include file="footer.jsp" %>
