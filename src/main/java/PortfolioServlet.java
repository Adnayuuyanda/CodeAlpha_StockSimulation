import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/portfolio")
public class PortfolioServlet extends HttpServlet {
    private final TradeDAO tradeDAO = new TradeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) // FIX: "private" → "protected"
            throws ServletException, IOException {
        if (!isLoggedIn(request)) { // FIX: renamed isLogged → isLoggedIn to match the method below
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) request.getSession().getAttribute("user");

        try {
            List<PortfolioItem> holdings = tradeDAO.getPortfolio(user.getUserId());
            List<Transcation> history = tradeDAO.getTransactionHistory(user.getUserId());

            double totalCost  = holdings.stream().mapToDouble(PortfolioItem::getCostBasis).sum();
            double totalValue = holdings.stream().mapToDouble(PortfolioItem::getMarketValue).sum();
            double totalUGL   = totalValue - totalCost;
            double totalUGLP  = totalCost > 0 ? (totalUGL / totalCost) * 100 : 0;

            request.setAttribute("holdings", holdings); // FIX: was setting holdings → history (copy-paste bug)
            request.setAttribute("history", history);
            request.setAttribute("totalCost", totalCost);
            request.setAttribute("totalValue", totalValue);
            request.setAttribute("totalUGL", totalUGL);
            request.setAttribute("totalUGLP", totalUGLP);

            request.getRequestDispatcher("portfolio.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Could not load portfolio: " + e.getMessage());
            request.getRequestDispatcher("portfolio.jsp").forward(request, response);
        }
    }

    private boolean isLoggedIn(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s != null && s.getAttribute("user") != null;
    }
}
