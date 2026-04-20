import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String username, String password) throws Exception {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        // FIX: first try-with-resources was PreparedStatement instead of Connection; rs was outside try block
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public User getById(int userId) throws Exception {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null; // FIX: "rs.next() : mapRow(rs) : null" — was using ":" instead of "?"
            }
        }
    }

    public void updateBalance(int userId, double newBalance) throws SQLException { // FIX: "update Balance" → "updateBalance"
        String sql = "UPDATE users SET balance = ? WHERE user_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) { // FIX: "prepapreStatement" → "prepareStatement"
            ps.setDouble(1, newBalance);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public boolean register(String username, String password, String email) throws SQLException {
        String sql = "INSERT INTO users (username, password, email, balance) VALUES (?, ?, ?, 176432)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) { // FIX: "ps.prepareStatement" → "c.prepareStatement"
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, email);
            return ps.executeUpdate() == 1; // FIX: "executedUpdate" → "executeUpdate"
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));      // FIX: "rs.getById" → "rs.getInt"
        u.setUserName(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setEmail(rs.getString("email"));
        u.setBalance(rs.getDouble("balance"));
        u.setCreatedAt(rs.getTimestamp("created_at")); // FIX: "setCreateAt" → "setCreatedAt"
        return u;
    }
}
