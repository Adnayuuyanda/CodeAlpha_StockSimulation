<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.jse.model.*,java.util.*" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt"  prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Trade — JSE Trader</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav>
    <a class="nav-brand" href="${pageContext.request.contextPath}/market"> <span>JSE</span> Trader</a>
    <a href="${pageContext.request.contextPath}/market">Market</a>
    <a href="${pageContext.request.contextPath}/trade" class="active">Trade</a>
    <a href="${pageContext.request.contextPath}/portfolio">Portfolio</a>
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
    <div class="page-title">Place a Trade</div>


    <c:if test="${not empty tradeResult}">
        <div class="alert ${success ? 'alert-success' : 'alert-error'}">
                ${tradeResult}
        </div>
    </c:if>

    <div style="display:grid;grid-template-columns:1fr 1fr;gap:24px;align-items:start">

        <div class="card">
            <div class="card-header"> Order Entry</div>

            <form method="get" action="${pageContext.request.contextPath}/trade" style="margin-bottom:18px">
                <div class="form-group">
                    <label for="tickerLookup">Look up a stock by ticker</label>
                    <div style="display:flex;gap:8px">
                        <input type="text" id="tickerLookup" name="ticker"
                               placeholder="e.g. AGL, MTN, NPN…"
                               value="${param.ticker}"
                               style="text-transform:uppercase;flex:1">
                        <button type="submit" class="btn btn-outline">Look Up</button>
                    </div>
                </div>
            </form>

            <c:choose>
                <c:when test="${not empty stock}">

                    <div style="background:#F8FAFC;border:1px solid var(--border);border-radius:8px;padding:14px;margin-bottom:18px">
                        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px">
                            <span class="ticker-badge" id="stockTicker">${stock.ticker}</span>
                            <span class="${stock.up ? 'change-up' : 'change-down'}" style="font-size:0.85rem">
                ${stock.up ? '▲' : '▼'}
                <fmt:formatNumber value="${stock.changePercent}" pattern="0.00"/>%
              </span>
                        </div>
                        <div style="font-weight:600;margin-bottom:2px">${stock.company}</div>
                        <div class="price" style="font-size:1.3rem"
                             id="stockPrice"
                             data-price="${stock.currentPrice}">
                            R <fmt:formatNumber value="${stock.currentPrice}" pattern="#,##0.00"/>
                        </div>
                        <div style="color:var(--muted);font-size:0.78rem;margin-top:4px">
                            Sector: ${stock.sector} &nbsp;|&nbsp;
                            Prev Close: R <fmt:formatNumber value="${stock.prevClose}" pattern="#,##0.00"/>
                        </div>
                    </div>


                    <form method="post" action="${pageContext.request.contextPath}/trade"
                          id="tradeForm" class="trade-form">
                        <input type="hidden" name="stockId" value="${stock.stockId}">

                        <div class="form-row">
                            <div class="form-group">
                                <label for="actionSelect">Order Type</label>
                                <select name="action" id="actionSelect">
                                    <option value="BUY">BUY</option>
                                    <option value="SELL">SELL</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="qtyInput">Quantity (shares)</label>
                                <input type="number" name="quantity" id="qtyInput"
                                       min="1" value="1" required>
                            </div>
                        </div>

                        <div class="cost-preview" id="costPreview">
                            Computing order value…
                        </div>

                        <div style="color:var(--muted);font-size:0.8rem;margin-bottom:14px">
                            Available cash: <strong>R <fmt:formatNumber value="${sessionScope.user.balance}" pattern="#,##0.00"/></strong>
                        </div>

                        <button type="submit" class="btn btn-primary" style="width:100%;padding:12px;font-size:1rem">
                            Submit Order
                        </button>
                    </form>

                </c:when>
                <c:otherwise>
                    <div class="alert alert-info">
                        Enter a JSE ticker symbol above (e.g. <strong>AGL</strong>, <strong>MTN</strong>,
                        <strong>SBK</strong>) to look up a stock and place a trade.
                    </div>
                    <a href="${pageContext.request.contextPath}/market" class="btn btn-outline">
                        ← Browse Market Board
                    </a>
                </c:otherwise>
            </c:choose>
        </div>


        <div class="card">
            <div class="card-header"> Popular JSE Stocks</div>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr><th>Ticker</th><th>Company</th><th>Sector</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="row" items="${applicationScope.quickStocks}">
                        <tr>
                            <td><span class="ticker-badge">${row.ticker}</span></td>
                            <td style="font-size:0.82rem">${row.company}</td>
                            <td><span class="badge-sector">${row.sector}</span></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/trade?ticker=${row.ticker}"
                                   class="btn btn-primary btn-sm">Select</a>
                            </td>
                        </tr>
                    </c:forEach>

                    <%-- Static fallback if applicationScope not pre-loaded --%>
                    <c:if test="${empty applicationScope.quickStocks}">
                        <tr><td><span class="ticker-badge">AGL</span></td><td>Anglo American</td><td><span class="badge-sector">Mining</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=AGL" class="btn btn-primary btn-sm">Select</a></td></tr>
                        <tr><td><span class="ticker-badge">MTN</span></td><td>MTN Group</td><td><span class="badge-sector">Telecom</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=MTN" class="btn btn-primary btn-sm">Select</a></td></tr>
                        <tr><td><span class="ticker-badge">SBK</span></td><td>Standard Bank</td><td><span class="badge-sector">Banking</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=SBK" class="btn btn-primary btn-sm">Select</a></td></tr>
                        <tr><td><span class="ticker-badge">NPN</span></td><td>Naspers</td><td><span class="badge-sector">Tech/Media</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=NPN" class="btn btn-primary btn-sm">Select</a></td></tr>
                        <tr><td><span class="ticker-badge">SOL</span></td><td>Sasol</td><td><span class="badge-sector">Energy</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=SOL" class="btn btn-primary btn-sm">Select</a></td></tr>
                        <tr><td><span class="ticker-badge">SHP</span></td><td>Shoprite Holdings</td><td><span class="badge-sector">Food Retail</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=SHP" class="btn btn-primary btn-sm">Select</a></td></tr>
                        <tr><td><span class="ticker-badge">GFI</span></td><td>Gold Fields</td><td><span class="badge-sector">Gold Mining</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=GFI" class="btn btn-primary btn-sm">Select</a></td></tr>
                        <tr><td><span class="ticker-badge">FSR</span></td><td>Firstrand</td><td><span class="badge-sector">Banking</span></td><td><a href="${pageContext.request.contextPath}/trade?ticker=FSR" class="btn btn-primary btn-sm">Select</a></td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

    </div>
</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
