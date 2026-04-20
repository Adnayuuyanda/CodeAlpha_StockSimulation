<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Redirect to market if already logged in, otherwise to login
    if (session != null && session.getAttribute("user") != null) {
        response.sendRedirect(request.getContextPath() + "/market");
    } else {
        response.sendRedirect(request.getContextPath() + "/login");
    }
%>
