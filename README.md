JSE Stock Trading Simulator
A functional, full-stack web application designed to simulate stock trading on the Johannesburg Stock Exchange. Users can practice market analysis, execute trades in real-time, and manage a personal investment portfolio.

🚀 Features
Live Market Ticker: Simulated real-time price fluctuations using JavaScript.

Portfolio Management: Track holdings, calculate cost basis, and view unrealized profit/loss (PnL).

Trading System: Execute BUY/SELL orders with automated average price recalculations.

Sector Filtering: Browse stocks by industry (Mining, Banking, Tech, etc.).

Secure Authentication: Session-based user login and registration system.

Transaction History: Full audit log of all completed trades.

🛠️ Tech Stack
Backend: Java Servlets (Jakarta EE)

Database: MariaDB / MySQL

Frontend: JSP, Vanilla JavaScript, CSS3 (Modern Variables)

Architecture: MVC (Model-View-Controller) with DAO (Data Access Object) pattern.

📋 Prerequisites
Java JDK 11 or higher

Apache Tomcat 9 or 10

MySQL/MariaDB Server

A JDBC Driver for MySQL/MariaDB

🔧 Installation & Setup
Database Setup:

Create a new database named stocksimulationjse.

Import the provided stocksimulationjse.sql file to set up tables and sample stock data.

Configuration:

Update your database credentials in the DatabaseConnection.java file.

Deployment:

Compile the project into a .war file or run it directly through an IDE like IntelliJ IDEA or Eclipse.

Deploy the application to your Tomcat server.

Access via http://localhost:8080/your-app-context/login.

📂 Project Structure
src/main/java: Backend logic (Servlets, DAOs, and Models).

src/main/webapp: Frontend pages (JSP) and styling (CSS/JS).

stocksimulationjse.sql: Database schema and initial market data.

📝 License
This project is for educational purposes as a demonstration of backend Java development and relational database management.
