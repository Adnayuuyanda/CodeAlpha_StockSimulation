public class PortfolioItem {
    private int portfolioId, userId, quantity;
    private Stock stock;
    private double avgBuyPrice;

    public PortfolioItem() {}

    public PortfolioItem(int portfolioId, int userId, int quantity, Stock stock, double avgBuyPrice) {
        this.portfolioId = portfolioId;
        this.userId = userId;
        this.quantity = quantity;
        this.avgBuyPrice = avgBuyPrice;
        this.stock = stock;
    }

    // Current market value of holdings
    public double getMarketValue() {
        if (stock != null) {
            return quantity * stock.getCurrentPrice();
        }
        return 0;
    }

    // total cost basis of holdings
    public double getCostBasis() {
        return quantity * avgBuyPrice;
    }

    // Unrealised gain/loss (absolute)
    public double getUnrealisedPnL() {
        return getMarketValue() - getCostBasis();
    }

    // Unrealised gain/loss as percentage — FIX: was calling getUGLP() recursively (infinite loop)
    public double getUnrealisedPnLPercent() {
        double cost = getCostBasis();
        if (cost == 0) return 0;
        return (getUnrealisedPnL() / cost) * 100;
    }

    public int getPortfolioId() { return portfolioId; }
    public void setPortfolioId(int portfolioId) { this.portfolioId = portfolioId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getAvgBuyPrice() { return avgBuyPrice; }
    public void setAvgBuyPrice(double avgBuyPrice) { this.avgBuyPrice = avgBuyPrice; }

    public Stock getStock() { return stock; }
    public void setStock(Stock stock) { this.stock = stock; }
}
