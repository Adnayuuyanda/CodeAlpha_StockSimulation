<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Error — JSE Trader</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav>
    <a class="nav-brand" href="${pageContext.request.contextPath}/market"> <span>JSE</span> Trader</a>
</nav>
<div class="container" style="padding-top:60px;text-align:center">
    <div style="font-size:4rem;margin-bottom:16px">⚠️</div>
    <h2 style="margin-bottom:12px">Something went wrong</h2>
    <p style="color:var(--muted);margin-bottom:24px">
        ${pageContext.errorData.statusCode == 404
                ? 'The page you requested could not be found.'
                : 'An unexpected server error occurred. Please try again.'}
    </p>
    <a href="${pageContext.request.contextPath}/market" class="btn btn-primary">← Back to Market</a>
</div>
</body>
</html>
