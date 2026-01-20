# AgroSmart - Agricultural Management System

AgroSmart is a comprehensive Java-based desktop application designed to streamline agricultural operations. This project was developed as part of the coursework for the **Enterprise Application Development** module at **NIBM** for the **BSc in Software Engineering** degree.

It assists field officers and administrators in managing farmers, crops, cultivations, and harvests effectively. The system provides insightful dashboards, robust transaction processing, and detailed reporting capabilities to support data-driven decision-making.

## 🚀 Features

### 🖥️ User Interfaces

The application features a modern Swing-based GUI styled for usability and efficiency.

#### Transaction UI: Harvest Management (`Harvests.java`)
This is a major functional module handling the end-to-end harvest recording process.
- **Workflow:**
  1.  **Cultivation Selection:** Users select from active cultivations (filtered by status: PLANTED/GROWING). The system auto-populates the crop type, farmer name, and unit price.
  2.  **Data Entry:** Users input Harvest Date, Quantity (kg), and Quality Grade (A, B, C).
  3.  **Automated Calculation:** Total Payment is auto-calculated based on: `Quantity * Unit Price * Grade Multiplier` (A=100%, B=85%, C=70%).
  4.  **Completion:** Upon saving, the system inserts a record into the `harvests` table and automatically updates the `cultivations` status to 'HARVESTED'.
- **Key Components:** Dynamic `JComboBox` for filtering active cultivations, Real-time calculation listeners on input fields.

#### Input UIs
- **Farmer Registration (`FarmerRegistration.java`):** A dedicated form for onboarding farmers. It captures personal details and contact information.
- **Cultivation Management:** Interfaces for assigning crops to specific fields and seasons.

### 🧩 Design Patterns

- **Static Factory Method:** The `Database.Connection` class uses a static factory method `getConnection()` to provide database connections on demand, ensuring centralized connection logic.
- **Event-Driven Architecture:** The Swing UI relies heavily on event listeners (ActionListeners, KeyListeners) to trigger business logic (e.g., calculating payments as you type).
- **Separation of Concerns (partial):** While using Swing, the application separates Data Access logic (SQL queries) into specific private methods like `loadDashboardData()` and `loadHarvestsTable()`, keeping the UI initialization code cleaner.

### 📊 Dashboard
The **Dashboard (`Dashboard.java`)** serves as the command center, offering an immediate snapshot of the farm's status:
- **Key Metrics Cards:**
    - **Active Farmers:** Total count of registered farmers.
    - **Current Season:** Displays the active agricultural season (e.g., "Fall").
    - **Pending Harvests:** Count of cultivations ready for harvest.
- **Activity Feed:** A table listing the 50 most recent cultivation activities, joining data from Farmers, Crops, and Fields tables to show a complete picture (Farmer Name, Crop, Area, Status, Yield).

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

### 🛡️ Exception Handling & Validations

The system prioritizes data integrity and application stability:
- **Input Validation:**
    - **Regex Checks:** Contact numbers in `FarmerRegistration` are validated against `\d{10,15}` to ensure correct format.
    - **Logical Validation:** Harvest quantities must be positive numbers. Users are prevented from submitting empty forms.
    - **Feedback:** `JOptionPane` dialogs provide clear success or error messages to the user.
- **Exception Handling:**
    - **Database Safety:** All SQL operations are wrapped in `try-catch` blocks. `SQLException`s are caught, logged to the console, and presented user-friendly error dialogs to prevent application crashes.
    - **Number Parsing:** Inputs like "Quantity" are safely parsed, with `NumberFormatException` caught to handle non-numeric inputs gracefully.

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

---
*Coursework for Enterprise Application Development @ NIBM (BSc in Software Engineering).*
