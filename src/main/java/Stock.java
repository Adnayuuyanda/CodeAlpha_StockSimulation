public class Stock {
    private int stockId;
    private String ticker, company, sector;
    private double currentPrice, prevClose;
    private long volume, marketCap;

    public Stock() {}

    public Stock(int stockId, String ticker, String company, String sector,
                 double currentPrice, double prevClose, long volume, long marketCap) {
        this.stockId = stockId;
        this.ticker = ticker;
        this.company = company;
        this.sector = sector; // FIX: sector was missing from constructor body
        this.currentPrice = currentPrice;
        this.prevClose = prevClose;
        this.volume = volume;
        this.marketCap = marketCap;
    }

    public double getChangePercent() {
        if (prevClose == 0) return 0;
        return ((currentPrice - prevClose) / prevClose) * 100; // FIX: was missing "/ prevClose"
    }

    public double getChange() {
        return currentPrice - prevClose;
    }

    public boolean isUp() {
        return currentPrice >= prevClose;
    }

    public int getStockId() { return stockId; }
    public void setStockId(int stockId) { this.stockId = stockId; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public double getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }

    public double getPrevClose() { return prevClose; }
    public void setPrevClose(double prevClose) { this.prevClose = prevClose; }

    public long getVolume() { return volume; }
    public void setVolume(long volume) { this.volume = volume; }

    public long getMarketCap() { return marketCap; }
    public void setMarketCap(long marketCap) { this.marketCap = marketCap; }

    @Override
    public String toString() {
        return String.format("Stock { %s | %s | R%.2f}", ticker, company, currentPrice); // FIX: "Sting {%" → "Stock { %s"
    }
}
