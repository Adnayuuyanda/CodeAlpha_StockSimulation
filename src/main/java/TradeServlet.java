import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/trade")
public class TradeServlet extends HttpServlet {

    private final TradeDAO tradeDAO = new TradeDAO();
    private final StockDAO stockDAO = new StockDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        String ticker = request.getParameter("ticker");
        if (ticker != null) {
            try {
                Stock stock = stockDAO.getBYTicker(ticker);
                request.setAttribute("stock", stock);
            } catch (Exception e) {
                request.setAttribute("error", e.getMessage());
            }
        }
        request.getRequestDispatcher("trade.jsp").forward(request, response); // FIX: "reponse" → "response"
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        int stockId = Integer.parseInt(request.getParameter("stockId"));
        int qty = Integer.parseInt(request.getParameter("quantity"));

        try {
            String result;
            if ("BUY".equals(action)) {
                result = tradeDAO.executeBuy(user.getUserId(), stockId, qty); // FIX: extra "user," param removed
            } else {
                result = tradeDAO.executeSell(user.getUserId(), stockId, qty); // FIX: extra "user," param removed
            }

            UserDAO userDAO = new UserDAO();
            User refreshed = userDAO.getById(user.getUserId());
            request.getSession().setAttribute("user", refreshed);

            request.setAttribute("tradeResult", result);
            request.setAttribute("success", result.startsWith("SUCCESS")); // FIX: single quotes → double quotes around "success"

            Stock stock = stockDAO.getById(stockId);
            request.setAttribute("stock", stock);
            request.getRequestDispatcher("trade.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("tradeResult", "Error: " + e.getMessage());
            request.getRequestDispatcher("trade.jsp").forward(request, response);
        }
    } // FIX: isLoggedIn method was nested inside doPost — moved outside

    private boolean isLoggedIn(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s != null && s.getAttribute("user") != null;
    }
}
