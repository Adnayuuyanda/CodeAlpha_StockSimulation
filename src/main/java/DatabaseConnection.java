import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // made getConnection() consistent and removed unused private connect()
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found", e);
        }
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/stocksimulationjse", "root", "");
    }

    private DatabaseConnection() {}
}
