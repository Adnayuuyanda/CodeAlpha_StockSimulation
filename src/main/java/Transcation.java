import java.sql.Timestamp;

public class Transcation {
    public enum Type { BUY, SELL }

    private int txnId, userId, stockId, quantity; // FIX: renamed "txtId" → "txnId" for consistency
    private String ticker, companyName;
    private Type txnType;
    private double price, totalValue;
    private Timestamp txnDate;

    public Transcation() {}

    public Transcation(int txnId, int userId, int stockId, int quantity,
                       Type txnType, double price, double totalValue) {
        this.txnId = txnId;
        this.userId = userId;
        this.stockId = stockId;
        this.txnType = txnType;
        this.price = price;
        this.quantity = quantity;
        this.totalValue = quantity * price;
    }

    public String getTypeLabel() {
        return txnType == Type.BUY ? "BUY" : "SELL";
    }

    public int getTxnId() { return txnId; }
    public void setTxnId(int txnId) { this.txnId = txnId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; } // FIX: "setuserId" → "setUserId"

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public Type getTxnType() { return txnType; }
    public void setTxnType(Type txnType) { this.txnType = txnType; }

    public double getTotalValue() { return totalValue; }
    public void setTotalValue(double totalValue) { this.totalValue = totalValue; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public Timestamp getTxnDate() { return txnDate; }
    public void setTxnDate(Timestamp txnDate) { this.txnDate = txnDate; } // FIX: parameter was missing from setter

    @Override
    public String toString() {
        return String.format("Txn{ %s %d x %s @ R%.2f = R%.2f}", txnType, quantity, ticker, price, totalValue);
    }
}
