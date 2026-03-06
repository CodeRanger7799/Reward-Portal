<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Confirm Redemption – Reward Redemption Portal" scope="request"/>
<c:set var="currentPage" value="catalog" scope="request"/>
<%@ include file="header.jsp" %>

    <div style="max-width:520px; margin:2rem auto;">
        <div class="card" style="padding:2rem; text-align:center;">

            <div style="font-size:3rem; margin-bottom:1rem;" aria-hidden="true">🎁</div>
            <h2 style="margin-bottom:0.5rem;">Confirm Redemption</h2>
            <p class="text-muted" style="margin-bottom:1.5rem;">
                Please review the details before confirming.
            </p>

            <%-- Item summary --%>
            <div style="background:#f8f9fa; border:1px solid #DEE2E6; border-radius:6px;
                        padding:1.25rem; margin-bottom:1.5rem; text-align:left;">
                <div style="display:flex; justify-content:space-between; margin-bottom:0.6rem;">
                    <span class="text-muted" style="font-size:0.9rem;">Item</span>
                    <span style="font-weight:700;"><s:property value="item.name"/></span>
                </div>
                <div style="display:flex; justify-content:space-between; margin-bottom:0.6rem;">
                    <span class="text-muted" style="font-size:0.9rem;">Points to deduct</span>
                    <span style="font-weight:700; color:#DC3545;">
                        − <s:property value="item.pointsRequired.intValue()"/> pts
                    </span>
                </div>
                <div style="display:flex; justify-content:space-between; border-top:1px solid #DEE2E6;
                            padding-top:0.6rem; margin-top:0.6rem;">
                    <span class="text-muted" style="font-size:0.9rem;">Your balance after</span>
                    <span style="font-weight:700; color:#28A745;">
                        <s:property value="(user.rewardPoints.subtract(item.pointsRequired)).intValue()"/> pts
                    </span>
                </div>
            </div>

            <%-- Confirm form --%>
            <form action="${pageContext.request.contextPath}/redeem" method="post">
                <input type="hidden" name="itemId" value="<s:property value='item.id'/>"/>
                <button type="submit" class="btn btn-success btn-lg btn-block"
                        style="margin-bottom:0.75rem;">
                    Confirm Redemption
                </button>
            </form>

            <%-- Cancel --%>
            <s:url var="backUrl" action="item">
                <s:param name="itemId"><s:property value="item.id"/></s:param>
            </s:url>
            <s:a href="%{backUrl}" class="btn btn-secondary btn-block">Cancel</s:a>

        </div>
    </div>

<%@ include file="footer.jsp" %>
