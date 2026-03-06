<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title><c:out value="${pageTitle != null ? pageTitle : 'Reward Redemption Portal'}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css"/>
    <c:if test="${autoRefresh == true}">
        <meta http-equiv="refresh" content="10"/>
    </c:if>
</head>
<body>

<header class="site-header" role="banner">
    <a href="${pageContext.request.contextPath}/dashboard" class="logo" aria-label="Reward Portal Home">
        <span class="logo-icon" aria-hidden="true">R</span>
        <span>Reward Portal</span>
    </a>

    <nav class="site-nav" role="navigation" aria-label="Main navigation">
        <a href="${pageContext.request.contextPath}/dashboard"
           class="${currentPage == 'dashboard' ? 'active' : ''}">Dashboard</a>
        <a href="${pageContext.request.contextPath}/catalog"
           class="${currentPage == 'catalog' ? 'active' : ''}">Catalog</a>
        <a href="${pageContext.request.contextPath}/history"
           class="${currentPage == 'history' ? 'active' : ''}">History</a>
    </nav>

    <div class="user-menu">
        <c:if test="${not empty sessionScope.rewardPoints}">
            <span class="points-badge" title="Your reward points balance">
                <c:out value="${sessionScope.rewardPoints}"/> pts
            </span>
        </c:if>

        <div style="position:relative;">
            <button class="user-dropdown-toggle" aria-haspopup="true" aria-expanded="false"
                    onclick="this.setAttribute('aria-expanded',
                        this.getAttribute('aria-expanded')==='true' ? 'false' : 'true');
                        this.nextElementSibling.style.display =
                        this.nextElementSibling.style.display === 'block' ? 'none' : 'block';">
                <c:choose>
                    <c:when test="${not empty sessionScope.username}">
                        <c:out value="${sessionScope.username}"/>
                    </c:when>
                    <c:otherwise>Account</c:otherwise>
                </c:choose>
            </button>
            <div class="user-dropdown-menu" role="menu">
                <a href="${pageContext.request.contextPath}/dashboard" role="menuitem">My Account</a>
                <a href="${pageContext.request.contextPath}/history" role="menuitem">History</a>
                <a href="${pageContext.request.contextPath}/logout" role="menuitem">Logout</a>
            </div>
        </div>
    </div>
</header>

<main class="site-main" role="main">
