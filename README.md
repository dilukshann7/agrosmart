# AgroSmart - Agricultural Management System

**AgroSmart** is a Java-based desktop application designed to streamline agricultural operations. This project was developed as part of the coursework for the **Enterprise Application Development** module at **NIBM** for the **BSc in Software Engineering** degree.

> [!NOTE]
> **University coursework.** It connects to a local MySQL server as `root` with no password, so use it only on your own computer with made-up data.

---

## Design Pattern

The system utilizes design patterns to ensure code maintainability:

- **Static Factory Method:** The `Database.Connection` class uses the `getConnection()` static factory method to provide database connections on demand.

---

## Professional Reporting

The system integrates **JasperReports** to provide reporting for decision making.

### 1. Farmer Quality & Performance

- **File:** `farmer_quality_performance_year.jrxml`
- **Decision Support:** Vital for analyzing top-performing farmers and crops over a 12-month period.
- **Data Complexity:** Utilizes a complex SQL query joining **5 Data Tables**:
  1. `harvests` (Yield, Grade, Payment)
  2. `cultivations` (Links Harvest to Farmer/Crop)
  3. `farmers` (Farmer Name)
  4. `crops` (Crop Name)
  5. `seasons` (Season Name)

### 2. Seasonal Crop Productivity & Payout Analysis

- **Files:** `agrosmart_seasonal_crop_yield_month.jrxml`, `agrosmart_seasonal_crop_yield_year.jrxml`
- **Decision Support:** Helps management understand seasonal trends in yields and financial expenditures.
- **Data Complexity:** Joins **4 Data Tables**: `harvests`, `cultivations`, `crops`, and `seasons`.
  
---

## Database Schema

AgroSmart uses **MySQL**:

| Table          | Function                                                                   |
| :------------- | :------------------------------------------------------------------------- |
| `users`        | System access control (Admin, Field Officer).                              |
| `farmers`      | Registry of beneficiaries.                                                 |
| `crops`        | Standard crop definitions and unit prices.                                 |
| `seasons`      | Agricultural seasons linked to specific dates.                             |
| `fields`       | Land details including size and location.                                  |
| `cultivations` | **Central Transaction Table** linking Farmers, Fields, Crops, and Seasons. |
| `harvests`     | Records final yield, quality, and financial payout.                        |

---

## Installation & Usage

### Prerequisites

- **Java Development Kit (JDK) 24**
- **MySQL Server** (Port 3306)

### Setup

1.  **Database:** Ensure MySQL is running.
2.  **Configuration:** If your MySQL root password is not empty, configure your credentials in:
    `src/Database/Connection.java`
3.  **Run:** The compiled executable (`.exe`) is available in the **Releases** section of this repository.
