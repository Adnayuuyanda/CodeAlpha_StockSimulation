import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockDAO {

    // FIX: method signature was "getAllStocks throws" (missing parens + return type)
    public List<Stock> getAllStocks() throws SQLException {
        List<Stock> list = new ArrayList<>();
        String sql = "SELECT * FROM stocks ORDER BY ticker"; // FIX: "WHERE * FROM" → "SELECT * FROM"
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql); // FIX: "prepareStatment" typo; also moved ResultSet inside try
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Stock getBYTicker(String ticker) throws SQLException {
        String sql = "SELECT * FROM stocks WHERE ticker = ?"; // FIX: "SELECT *FROM" → "SELECT * FROM"
        try (Connection c = DatabaseConnection.getConnection(); // FIX: first try-with-resources was PreparedStatement, not Connection
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ticker);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Stock getById(int stockId) throws SQLException {
        String sql = "SELECT * FROM stocks WHERE stock_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, stockId);
            try (ResultSet rs = ps.executeQuery()) { // FIX: "Result" → "ResultSet"
                return rs.next() ? mapRow(rs) : null; // FIX: "mapRow" alone → "mapRow(rs)"
            }
        }
    }

    public List<Stock> getBySector(String sector) throws SQLException {
        List<Stock> list = new ArrayList<>();
        String sql = "SELECT * FROM stocks WHERE sector = ? ORDER BY ticker"; // FIX: "SELECT *FROM"
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sector);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void updatePrice(int stockId, double newPrice) throws SQLException {
        String sql = "UPDATE stocks SET prev_close = current_price, current_price = ? WHERE stock_id = ?"; // FIX: missing "=" before "?"
        try (Connection c = DatabaseConnection.getConnection(); // FIX: "Connecton" → "Connection"
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, newPrice);
            ps.setInt(2, stockId);
            ps.executeUpdate();
        }
        recordPriceHistory(stockId, newPrice);
    }

    private void recordPriceHistory(int stockId, double price) throws SQLException {
        String sql = "INSERT INTO price_history(stock_id, price) VALUES(?,?)"; // FIX: "user_id" → "stock_id" (wrong column name)
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, stockId);
            ps.setDouble(2, price);
            ps.executeUpdate();
        }
    }

    private Stock mapRow(ResultSet rs) throws SQLException { // FIX: "Result" → "ResultSet"
        Stock s = new Stock();
        s.setStockId(rs.getInt("stock_id"));
        s.setTicker(rs.getString("ticker"));
        s.setCompany(rs.getString("company"));
        s.setSector(rs.getString("sector"));
        s.setCurrentPrice(rs.getDouble("current_price"));
        s.setPrevClose(rs.getDouble("prev_close"));
        s.setVolume(rs.getLong("volume"));
        s.setMarketCap(rs.getLong("market_cap"));
        return s;
    }
}
