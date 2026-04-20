import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TradeDAO {
    private static final StockDAO stockDAO = new StockDAO();

    public List<PortfolioItem> getPortfolio(int userId) throws SQLException {
        List<PortfolioItem> items = new ArrayList<>();
        // FIX: missing "s.*", "= s.stock_id", and space before "WHERE" in SQL concatenation
        String sql = "SELECT p.*, s.* FROM portfolio p "
                + "JOIN stocks s ON p.stock_id = s.stock_id "
                + "WHERE p.user_id = ? AND p.quantity > 0 "
                + "ORDER BY s.ticker";
        // FIX: try-with-resources was split incorrectly — ps.executeQuery() was outside the try block
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { // FIX: "Result" → "ResultSet"
                while (rs.next()) {
                    Stock stock = new Stock();
                    stock.setStockId(rs.getInt("stock_id"));
                    stock.setTicker(rs.getString("ticker"));
                    stock.setCompany(rs.getString("company"));
                    stock.setSector(rs.getString("sector"));
                    stock.setCurrentPrice(rs.getDouble("current_price")); // FIX: getString → getDouble
                    stock.setPrevClose(rs.getDouble("prev_close"));        // FIX: getString → getDouble

                    PortfolioItem item = new PortfolioItem();
                    item.setPortfolioId(rs.getInt("portfolio_id")); // FIX: "portfolioId" → "portfolio_id" (DB column name)
                    item.setUserId(userId);
                    item.setStock(stock);
                    item.setQuantity(rs.getInt("quantity"));
                    item.setAvgBuyPrice(rs.getDouble("avg_buy_price")); // FIX: trailing underscore "avg_buy_price_"
                    items.add(item);
                }
            }
        }
        return items; // FIX: was placed outside the method body
    }

    public int getHolding(int userId, int stockId) throws SQLException {
        String sql = "SELECT quantity FROM portfolio WHERE user_id = ? AND stock_id = ?";
        // FIX: try-with-resources was split; rs.executeQuery() was outside the try block
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("quantity") : 0;
            }
        }
    }

    public String executeBuy(int userId, int stockId, int qty) throws SQLException {
        Stock stock = stockDAO.getById(stockId);
        if (stock == null) return "ERROR: Stock not found.";

        double cost = stock.getCurrentPrice() * qty;

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                double balance = getBalance(c, userId);
                if (balance < cost) {
                    c.rollback();
                    return String.format("ERROR: Insufficient funds. Need R%.2f, have R%.2f", cost, balance); // FIX: "%2f" → "%.2f"
                }
                updateBalance(c, userId, balance - cost);

                int existing = getHoldingConn(c, userId, stockId);
                double existAvg = getAvgBuyPrice(c, userId, stockId);
                double newAvg = existing == 0
                        ? stock.getCurrentPrice()
                        : ((existAvg * existing) + (stock.getCurrentPrice() * qty)) / (existing + qty);

                upsertPortfolio(c, userId, stockId, existing + qty, newAvg);
                insertTransaction(c, userId, stockId, "BUY", qty, stock.getCurrentPrice(), cost);

                c.commit();
                return String.format("SUCCESS: Bought %d shares of %s @ R%.2f. Total: R%.2f", // FIX: "Bought%d" missing space; "R%2.f" → "R%.2f"
                        qty, stock.getTicker(), stock.getCurrentPrice(), cost);
            } catch (Exception e) {
                c.rollback();
                throw new RuntimeException("BUY failed: " + e.getMessage(), e); // FIX: "+" + e.getMessage() was wrong syntax
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public String executeSell(int userId, int stockId, int qty) throws SQLException {
        Stock stock = stockDAO.getById(stockId); // FIX: "new StockDAO()(stockId)" → "stockDAO.getById(stockId)"
        if (stock == null) return "ERROR: Stock not found.";

        double proceeds = stock.getCurrentPrice() * qty;

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int holding = getHoldingConn(c, userId, stockId);
                if (holding < qty) {
                    c.rollback();
                    return String.format("ERROR: You only hold %d shares of %s", holding, stock.getTicker());
                }
                double avgBuy = getAvgBuyPrice(c, userId, stockId);
                upsertPortfolio(c, userId, stockId, holding - qty, avgBuy);

                double balance = getBalance(c, userId);
                updateBalance(c, userId, balance + proceeds);

                insertTransaction(c, userId, stockId, "SELL", qty, stock.getCurrentPrice(), proceeds); // FIX: "insertTranscaction" → "insertTransaction"

                c.commit();
                return String.format("SUCCESS: Sold %d shares of %s @ R%.2f. Proceeds: R%.2f",
                        qty, stock.getTicker(), stock.getCurrentPrice(), proceeds);
            } catch (Exception e) { // FIX: "Excetion" → "Exception"
                c.rollback();
                throw new SQLException("Sell failed: " + e.getMessage(), e);
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public List<Transcation> getTransactionHistory(int userId) throws SQLException {
        List<Transcation> list = new ArrayList<>();
        // FIX: missing space before "WHERE" in SQL concatenation
        String sql = "SELECT t.*, s.ticker, s.company FROM transactions t "
                + "JOIN stocks s ON t.stock_id = s.stock_id "
                + "WHERE t.user_id = ? ORDER BY t.txn_date DESC LIMIT 50";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transcation tx = new Transcation(); // FIX: "new transaction()" → "new Transcation()"
                    tx.setTxnId(rs.getInt("txn_id")); // FIX: "setTxnId" (matches field txtId renamed to txnId below)
                    tx.setUserId(userId);              // FIX: "setuserId" → "setUserId"
                    tx.setStockId(rs.getInt("stock_id"));
                    tx.setTicker(rs.getString("ticker"));
                    tx.setCompanyName(rs.getString("company"));
                    tx.setTxnType("BUY".equals(rs.getString("txn_type"))
                            ? Transcation.Type.BUY : Transcation.Type.SELL);
                    tx.setQuantity(rs.getInt("quantity"));
                    tx.setPrice(rs.getDouble("price"));
                    tx.setTotalValue(rs.getDouble("total_value"));
                    tx.setTxnDate(rs.getTimestamp("txn_date")); // FIX: "getTimeStamp" → "getTimestamp"
                    list.add(tx);
                }
            }
        }
        return list;
    }

    // ── Helpers (all accept an existing Connection) ──────────────────────────

    private double getBalance(Connection c, int userId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT balance FROM users WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("balance") : 0;
            }
        }
    }

    private void updateBalance(Connection c, int userId, double newBalance) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET balance = ? WHERE user_id = ?")) { // FIX: "UPDATE user" → "UPDATE users"
            ps.setDouble(1, newBalance);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    // FIX: signature had wrong extra parameter "double newBalance" — should only be userId + stockId
    private int getHoldingConn(Connection c, int userId, int stockId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT quantity FROM portfolio WHERE user_id = ? AND stock_id = ?")) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("quantity") : 0;
            }
        }
    }

    private double getAvgBuyPrice(Connection c, int userId, int stockId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT avg_buy_price FROM portfolio WHERE user_id = ? AND stock_id = ?")) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("avg_buy_price") : 0;
            }
        }
    }

    private void upsertPortfolio(Connection c, int userId, int stockId, int qty, double avgPrice)
            throws SQLException {
        // FIX: was inserting into "transaction" table instead of "portfolio"; wrong ON DUPLICATE KEY UPDATE
        String sql = "INSERT INTO portfolio (user_id, stock_id, quantity, avg_buy_price) "
                + "VALUES (?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE quantity = ?, avg_buy_price = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            ps.setInt(3, qty);
            ps.setDouble(4, avgPrice);
            ps.setInt(5, qty);
            ps.setDouble(6, avgPrice);
            ps.executeUpdate();
        }
    }

    private void insertTransaction(Connection c, int userId, int stockId, String type,
                                   int qty, double price, double total) throws SQLException {
        // FIX: was inserting into "portfolio" table instead of "transactions"; qty was set as Double not Int
        String sql = "INSERT INTO transactions (user_id, stock_id, txn_type, quantity, price, total_value) "
                + "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, stockId);
            ps.setString(3, type);
            ps.setInt(4, qty);    // FIX: setDouble → setInt for quantity
            ps.setDouble(5, price);
            ps.setDouble(6, total);
            ps.executeUpdate();   // FIX: "executedUpdate()" → "executeUpdate()"
        }
    }
}
