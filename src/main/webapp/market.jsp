<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.jse.model.*,java.util.*" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt"  prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>JSE Market Data</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>


<nav>
    <a class="nav-brand" href="${pageContext.request.contextPath}/market">
         <span>JSE</span> Trader
    </a>
    <a href="${pageContext.request.contextPath}/market" class="active">Market</a>
    <a href="${pageContext.request.contextPath}/trade">Trade</a>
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
    <div class="page-title">JSE Market Board</div>

    <%-- Sector filter + search --%>
    <div class="filter-bar">
        <select id="sectorFilter">
            <option value="" ${empty selectedSector ? 'selected' : ''}>All Sectors</option>
            <option value="Mining"              ${selectedSector=='Mining' ? 'selected' : ''}>Mining</option>
            <option value="Gold Mining"         ${selectedSector=='Gold Mining' ? 'selected' : ''}>Gold Mining</option>
            <option value="Platinum Mining"     ${selectedSector=='Platinum Mining' ? 'selected' : ''}>Platinum Mining</option>
            <option value="Precious Metals"     ${selectedSector=='Precious Metals' ? 'selected' : ''}>Precious Metals</option>
            <option value="Coal Mining"         ${selectedSector=='Coal Mining' ? 'selected' : ''}>Coal Mining</option>
            <option value="Banking"             ${selectedSector=='Banking' ? 'selected' : ''}>Banking</option>
            <option value="Insurance"           ${selectedSector=='Insurance' ? 'selected' : ''}>Insurance</option>
            <option value="Financial Services"  ${selectedSector=='Financial Services' ? 'selected' : ''}>Financial Services</option>
            <option value="Retail"              ${selectedSector=='Retail' ? 'selected' : ''}>Retail</option>
            <option value="Food Retail"         ${selectedSector=='Food Retail' ? 'selected' : ''}>Food Retail</option>
            <option value="Telecommunications"  ${selectedSector=='Telecommunications' ? 'selected' : ''}>Telecommunications</option>
            <option value="Technology/Media"    ${selectedSector=='Technology/Media' ? 'selected' : ''}>Technology/Media</option>
            <option value="Pharmaceuticals"     ${selectedSector=='Pharmaceuticals' ? 'selected' : ''}>Pharmaceuticals</option>
            <option value="Healthcare Services" ${selectedSector=='Healthcare Services' ? 'selected' : ''}>Healthcare Services</option>
            <option value="Energy/Chemicals"    ${selectedSector=='Energy/Chemicals' ? 'selected' : ''}>Energy/Chemicals</option>
            <option value="Conglomerate"        ${selectedSector=='Conglomerate' ? 'selected' : ''}>Conglomerate</option>
            <option value="Investment Holding"  ${selectedSector=='Investment Holding' ? 'selected' : ''}>Investment Holding</option>
        </select>
        <input type="text" id="stockSearch" placeholder="  Search company or ticker…">
    </div>


    <div class="card" style="padding:0;">
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Ticker</th>
                    <th>Company</th>
                    <th>Sector</th>
                    <th>Price (ZAR)</th>
                    <th>Change</th>
                    <th>Change %</th>
                    <th>Volume</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody class="market-rows">
                <c:forEach var="s" items="${stocks}">
                    <c:set var="up" value="${s.currentPrice >= s.prevClose}"/>
                    <tr>
                        <td><span class="ticker-badge">${s.ticker}</span></td>
                        <td style="font-weight:600">${s.company}</td>
                        <td><span class="badge-sector">${s.sector}</span></td>
                        <td class="price">
                <span data-live-price="${s.currentPrice}" data-prev="${s.prevClose}">
                  R <fmt:formatNumber value="${s.currentPrice}" pattern="#,##0.00"/>
                </span>
                        </td>
                        <td class="${up ? 'change-up' : 'change-down'}">
                                ${up ? '▲' : '▼'}
                            <fmt:formatNumber value="${s.change}" pattern="#,##0.00"/>
                        </td>
                        <td class="${up ? 'change-up' : 'change-down'}">
                            <fmt:formatNumber value="${s.changePercent}" pattern="0.00"/>%
                        </td>
                        <td style="color:var(--muted);font-size:0.82rem;">
                            <fmt:formatNumber value="${s.volume}" pattern="#,###"/>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/trade?ticker=${s.ticker}"
                               class="btn btn-primary btn-sm">Trade</a>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty stocks}">
                    <tr><td colspan="8" style="text-align:center;padding:30px;color:var(--muted)">
                        No stocks found.
                    </td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <p style="color:var(--muted);font-size:0.78rem;text-align:right;margin-top:6px;">
        Prices refresh every 3 seconds (simulated). JSE prices in South African Rand (ZAR / cents).
    </p>
</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
