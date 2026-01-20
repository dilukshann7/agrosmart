# AgroSmart - Agricultural Management System

AgroSmart is a comprehensive Java-based desktop application designed to streamline agricultural operations. This project was developed as part of the coursework for the **Enterprise Application Development** module at **NIBM** for the **BSc in Software Engineering** degree.

### 🧩 Design Patterns

- **Static Factory Method:** The `Database.Connection` class uses a static factory method `getConnection()` to provide database connections on demand, ensuring centralized connection logic.
- **Separation of Concerns (partial):** While using Swing, the application separates Data Access logic (SQL queries) into specific private methods like `loadDashboardData()` and `loadHarvestsTable()`, keeping the UI initialization code cleaner.

### 📑 Reports

The system integrates **JasperReports** for professional-grade reporting.

#### Major Report: Farmer Quality & Performance
**File:** `farmer_quality_performance_year.jrxml`
- **Crucial Decision Support:** This report is vital for analyzing which farmers and crops are performing best over the last year. It helps in deciding future crop allocations and farmer bonuses.
- **Data Complexity:** It utilizes a complex SQL query joining **5 Data Tables**:
    1.  `harvests` (Yield, Grade, Payment)
    2.  `cultivations` (Links Harvest to Farmer/Crop)
    3.  `farmers` (Farmer Name)
    4.  `crops` (Crop Name)
    5.  `seasons` (Season Name)
- **Features:** Grouping by Farmer, calculating payout totals, and filtering data for the last 365 days.

### 💾 Database Schema
The application uses **MySQL** with a relational schema:
- `users`: System access control (Admin, Field Officer).
- `farmers`: Registry of beneficiaries.
- `crops`: Standard crop definitions and unit prices.
- `seasons`: Agricultural seasons link to dates.
- `fields`: Land details (Size, Location).
- `cultivations`: The central transaction table linking Farmers, Fields, Crops, and Seasons.
- `harvests`: Records the final yield and financial payout.

## 📦 Installation & Usage

### Prerequisites
- **Java Development Kit (JDK) 24.**
- MySQL Server (Port 3306).

### Setup
1.  Ensure MySQL is running. The application will automatically create the database `agrosmart` and all necessary tables on the first run.
2.  Configure database credentials in `src/Database/Connection.java` if your MySQL root password is not empty.

### Executable
The compiled executable (`.exe`) can be found in the **Releases** section of this repository.
