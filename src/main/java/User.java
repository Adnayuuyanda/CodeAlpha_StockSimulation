import java.sql.Timestamp;

public class User {
    private int userId;
    private String userName, password, email;
    private double balance;
    private Timestamp createdAt;

    public User() {}

    public User(int userId, String userName, String password, String email, double balance) {
        this.userId = userId;
        this.userName = userName;
        this.password = password; // FIX: password was missing from constructor body
        this.email = email;
        this.balance = balance;
    }

    public void deductBalance(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount > balance) throw new IllegalStateException("Insufficient funds");
        this.balance -= amount;
    }

    public void creditBalance(double amount) {
        this.balance += amount;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    // Alias so JSP EL ${user.username} resolves correctly (EL looks for getUsername())
    public String getUsername() { return userName; }
    public void setUsername(String userName) { this.userName = userName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; } // FIX: parameter missing from setter; renamed createAt → createdAt

    @Override
    public String toString() {
        return String.format("User { %s | Balance: R%.2f}", userName, balance); // FIX: missing format specifier for userName
    }
}