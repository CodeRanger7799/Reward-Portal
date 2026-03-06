<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Redemption Successful – Reward Redemption Portal" scope="request"/>
<c:set var="currentPage" value="catalog" scope="request"/>
<%@ include file="header.jsp" %>

    <div style="max-width:560px; margin:2rem auto;">

        <%-- Success banner --%>
        <div style="text-align:center; margin-bottom:1.5rem;">
            <div style="font-size:4rem; margin-bottom:0.5rem;" aria-hidden="true">✅</div>
            <h2 style="color:#28A745; margin-bottom:0.25rem;">Redemption Successful!</h2>
            <p class="text-muted">Your item has been redeemed. Details are below.</p>
        </div>

        <%-- Confirmation card --%>
        <div class="card" style="padding:1.75rem;">

            <h3 class="card-title">Redemption Details</h3>

            <table style="width:100%; border-collapse:collapse; font-size:0.95rem;">
                <tr style="border-bottom:1px solid #DEE2E6;">
                    <td style="padding:0.65rem 0; color:#6c757d; width:45%;">Transaction ID</td>
                    <td style="padding:0.65rem 0; font-family:'Roboto Mono',monospace;
                               font-weight:700; color:#212529;">
                        <s:property value="redemption.transactionId"/>
                    </td>
                </tr>
                <tr style="border-bottom:1px solid #DEE2E6;">
                    <td style="padding:0.65rem 0; color:#6c757d;">Item Redeemed</td>
                    <td style="padding:0.65rem 0; font-weight:700;">
                        <s:property value="item.name"/>
                    </td>
                </tr>
                <tr style="border-bottom:1px solid #DEE2E6;">
                    <td style="padding:0.65rem 0; color:#6c757d;">Points Deducted</td>
                    <td style="padding:0.65rem 0; font-weight:700; color:#DC3545;">
                        − <s:property value="redemption.pointsDeducted.intValue()"/> pts
                    </td>
                </tr>
                <tr style="border-bottom:1px solid #DEE2E6;">
                    <td style="padding:0.65rem 0; color:#6c757d;">New Balance</td>
                    <td style="padding:0.65rem 0; font-weight:700; color:#28A745;">
                        <s:property value="user.rewardPoints.intValue()"/> pts
                    </td>
                </tr>
                <tr>
                    <td style="padding:0.65rem 0; color:#6c757d;">Date &amp; Time</td>
                    <td style="padding:0.65rem 0;">
                        <s:property value="redemption.redeemedAt"/>
                    </td>
                </tr>
            </table>

            <div style="margin-top:1.5rem; display:flex; gap:0.75rem; flex-wrap:wrap;">
                <a href="${pageContext.request.contextPath}/catalog"
                   class="btn btn-primary" style="flex:1; text-align:center;">
                    Continue Shopping
                </a>
                <a href="${pageContext.request.contextPath}/dashboard"
                   class="btn btn-secondary" style="flex:1; text-align:center;">
                    Go to Dashboard
                </a>
            </div>

        </div>
    </div>

<%@ include file="footer.jsp" %>
