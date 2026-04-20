import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/market")
public class MarketServlet extends HttpServlet {
    private final StockDAO stockDAO = new StockDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login"); // FIX: removed broken inline brace syntax
            return;
        }
        try {
            String sector = request.getParameter("sector");
            // FIX: missing "&&" between conditions (was "sector != null !sector.isEmpty()")
            List<Stock> stocks = (sector != null && !sector.isEmpty())
                    ? stockDAO.getBySector(sector)
                    : stockDAO.getAllStocks();
            request.setAttribute("stocks", stocks);
            request.setAttribute("selectedSector", sector == null ? "" : sector);
            request.getRequestDispatcher("market.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Could not load market data: " + e.getMessage());
            request.getRequestDispatcher("market.jsp").forward(request, response);
        }
    }

    private boolean isLoggedIn(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        return s != null && s.getAttribute("user") != null; // FIX: "s != &&" → "s != null &&"
    }
}
