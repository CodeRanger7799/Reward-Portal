<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>500 – Server Error | Reward Redemption Portal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css"/>
</head>
<body>
<div class="error-page">
    <div class="error-code" aria-hidden="true">500</div>
    <h2>Something Went Wrong</h2>
    <p class="text-muted mb-2">We encountered an error processing your request. Please try again or contact support.</p>
    <a href="${pageContext.request.contextPath}/" class="btn btn-primary">Return to Home</a>
</div>
</body>
</html>
