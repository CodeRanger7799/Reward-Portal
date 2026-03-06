<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>Login – Reward Redemption Portal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css"/>
</head>
<body>

<div class="login-page">

    <%-- Logo / branding --%>
    <div class="login-logo">
        <div class="logo-icon" aria-hidden="true">R</div>
        <h1>Reward Redemption Portal</h1>
    </div>

    <div class="form-card">

        <%-- ── Account locked message ─────────────────────────────────────── --%>
        <s:if test="lockUntilMessage != null && lockUntilMessage != ''">
            <div class="alert alert-danger" role="alert" aria-live="assertive">
                <strong>&#128274; Account Locked</strong><br/>
                <s:property value="lockUntilMessage"/>
                <br/>
                <small>Please contact support if you need immediate assistance.</small>
            </div>
        </s:if>

        <%-- ── General error message (invalid credentials) ────────────────── --%>
        <s:elseif test="errorMessage != null && errorMessage != ''">
            <div class="alert alert-danger" role="alert" aria-live="assertive">
                <strong>&#9888; Login Failed</strong><br/>
                Invalid username or password. Please try again.
            </div>
        </s:elseif>

        <%-- ── Remaining attempts warning (shown after first failure) ─────── --%>
        <s:if test="remainingAttempts > 0 && (lockUntilMessage == null || lockUntilMessage == '')">
            <div class="alert alert-warning" role="alert" aria-live="polite">
                <strong>&#9888; Warning:</strong>
                <s:property value="remainingAttempts"/> attempt(s) remaining before your account is locked for 30 minutes.
            </div>
        </s:if>

        <%-- ── Login form ──────────────────────────────────────────────────── --%>
        <s:form action="login" method="post" cssClass="login-form" theme="simple">

            <div class="form-group">
                <label class="form-label" for="username">Username</label>
                <s:textfield name="username" id="username"
                             cssClass="form-control"
                             placeholder="Enter your username"
                             required="true"
                             autocomplete="username"/>
            </div>

            <div class="form-group">
                <label class="form-label" for="password">Password</label>
                <s:password name="password" id="password"
                            cssClass="form-control"
                            placeholder="Enter your password"
                            required="true"
                            autocomplete="current-password"
                            showPassword="false"/>
            </div>

            <div class="form-group mt-2">
                <button type="submit" class="btn btn-primary btn-block btn-lg"
                        <s:if test="lockUntilMessage != null && lockUntilMessage != ''">disabled aria-disabled="true"</s:if>>
                    LOGIN
                </button>
            </div>

        </s:form>

    </div><%-- /.form-card --%>

    <%-- ── Footer links ─────────────────────────────────────────────────── --%>
    <p class="mt-2 text-muted" style="font-size:0.9rem; text-align:center;">
        <a href="#">Forgot Password?</a>
        &nbsp;|&nbsp;
        <a href="#">Contact Support</a>
    </p>

</div><%-- /.login-page --%>

</body>
</html>
