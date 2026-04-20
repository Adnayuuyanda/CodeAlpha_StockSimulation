<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>JSE Trader — Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="login-wrap">
    <div class="login-card">
        <div class="login-logo">
            <h1>JSE <span>Trader</span></h1>
            <p>Simulated Johannesburg Stock Exchange</p>
        </div>

        <%-- Error message --%>
        <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error">${error}</div>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" placeholder="Enter username"
                       value="${param.username}" required autofocus>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="Enter password" required>
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;margin-top:8px;padding:12px;">
                Log In
            </button>
        </form>

        <p style="text-align:center;margin-top:20px;color:var(--muted);font-size:0.82rem;">
            Demo credentials: <strong>demo</strong> / <strong>demo1234</strong><br>
            Starting capital: <strong>R 100,000.00</strong>
        </p>
    </div>
</div>

</body>
</html>
