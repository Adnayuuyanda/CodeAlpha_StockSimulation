<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.jse.model.*,java.util.*" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt"  prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Portfolio — JSE Trader</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>


<nav>
    <a class="nav-brand" href="${pageContext.request.contextPath}/market"> <span>JSE</span> Trader</a>
    <a href="${pageContext.request.contextPath}/market">Market</a>
    <a href="${pageContext.request.contextPath}/trade">Trade</a>
    <a href="${pageContext.request.contextPath}/portfolio" class="active">Portfolio</a>
    <div class="nav-spacer"></div>
    <span class="nav-balance">
    R <fmt:formatNumber value="${sessionScope.user.balance}" pattern="#,##0.00"/>
  </span>
    <form method="post" action="${pageContext.request.contextPath}/login" style="margin:0">
        <input type="hidden" name="action" value="logout">
        <button type="submit" class="btn-logout">Logout</button>
    </form>
</nav>

<div class="container">
    <div class="page-title">My Portfolio — ${sessionScope.user.username}</div>

    <%-- Summary stats --%>
    <div class="stats-row">
        <div class="stat-card">
            <div class="stat-label">Cash Balance</div>
            <div class="stat-value">R <fmt:formatNumber value="${sessionScope.user.balance}" pattern="#,##0.00"/></div>
            <div class="stat-sub">Available to invest</div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Portfolio Value</div>
            <div class="stat-value">R <fmt:formatNumber value="${totalValue}" pattern="#,##0.00"/></div>
            <div class="stat-sub">Current market value</div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Cost Basis</div>
            <div class="stat-value">R <fmt:formatNumber value="${totalCost}" pattern="#,##0.00"/></div>
            <div class="stat-sub">Total invested</div>
        </div>
        <div class="stat-card ${totalPnL >= 0 ? 'stat-up' : 'stat-down'}">
            <div class="stat-label">Unrealised P&amp;L</div>
            <div class="stat-value">
                ${totalPnL >= 0 ? '+' : ''}R <fmt:formatNumber value="${totalPnL}" pattern="#,##0.00"/>
            </div>
            <div class="stat-sub">
                <fmt:formatNumber value="${totalPnLPct}" pattern="0.00"/>% return
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-label">Total Net Worth</div>
            <div class="stat-value" style="color:var(--jse-green)">
                R <fmt:formatNumber value="${sessionScope.user.balance + totalValue}" pattern="#,##0.00"/>
            </div>
            <div class="stat-sub">Cash + Holdings</div>
        </div>
    </div>


    <div class="card">
        <div class="card-header"> Current Holdings</div>

        <c:choose>
            <c:when test="${not empty holdings}">
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Ticker</th>
                            <th>Company</th>
                            <th>Qty</th>
                            <th>Avg Buy Price</th>
                            <th>Current Price</th>
                            <th>Market Value</th>
                            <th>P&amp;L</th>
                            <th>P&amp;L %</th>
                            <th>Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="h" items="${holdings}">
                            <c:set var="profit" value="${h.unrealisedPnL >= 0}"/>
                            <tr>
                                <td><span class="ticker-badge">${h.stock.ticker}</span></td>
                                <td style="font-weight:600">${h.stock.company}</td>
                                <td style="font-weight:600">${h.quantity}</td>
                                <td class="price">R <fmt:formatNumber value="${h.avgBuyPrice}" pattern="#,##0.00"/></td>
                                <td class="price">R <fmt:formatNumber value="${h.stock.currentPrice}" pattern="#,##0.00"/></td>
                                <td class="price">R <fmt:formatNumber value="${h.marketValue}" pattern="#,##0.00"/></td>
                                <td class="${profit ? 'change-up' : 'change-down'}">
                                        ${profit ? '+' : ''}R <fmt:formatNumber value="${h.unrealisedPnL}" pattern="#,##0.00"/>
                                </td>
                                <td class="${profit ? 'change-up' : 'change-down'}">
                                        ${profit ? '+' : ''}<fmt:formatNumber value="${h.unrealisedPnLPercent}" pattern="0.00"/>%
                                </td>
                                <td style="display:flex;gap:6px">
                                    <a href="${pageContext.request.contextPath}/trade?ticker=${h.stock.ticker}"
                                       class="btn btn-buy btn-sm">Buy</a>
                                    <a href="${pageContext.request.contextPath}/trade?ticker=${h.stock.ticker}"
                                       class="btn btn-sell btn-sm">Sell</a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-info">
                    You have no open positions.
                    <a href="${pageContext.request.contextPath}/market">Browse the market board</a> to start trading.
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <div class="card-header"> Recent Transactions (last 50)</div>

        <c:choose>
            <c:when test="${not empty history}">
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Date &amp; Time</th>
                            <th>Type</th>
                            <th>Ticker</th>
                            <th>Company</th>
                            <th>Qty</th>
                            <th>Price</th>
                            <th>Total</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="tx" items="${history}">
                            <tr>
                                <td style="color:var(--muted);font-size:0.8rem;white-space:nowrap">
                                    <fmt:formatDate value="${tx.txnDate}" pattern="dd MMM yyyy HH:mm"/>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${tx.txnType.name() == 'BUY'}">
                                            <span class="badge-buy">BUY</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge-sell">SELL</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><span class="ticker-badge">${tx.ticker}</span></td>
                                <td style="font-size:0.85rem">${tx.companyName}</td>
                                <td>${tx.quantity}</td>
                                <td class="price">R <fmt:formatNumber value="${tx.price}" pattern="#,##0.00"/></td>
                                <td class="price" style="font-weight:700">
                                    R <fmt:formatNumber value="${tx.totalValue}" pattern="#,##0.00"/>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-info">No transactions yet.</div>
            </c:otherwise>
        </c:choose>
    </div>

</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
