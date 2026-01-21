package Database;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Connection {

    public static java.sql.Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/agrosmart", "root", "");
    }

    public static void initialize() {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", "root", "");
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS agrosmart");
            stmt.executeUpdate("USE agrosmart");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    role ENUM('ADMIN', 'FIELD_OFFICER', 'BUYER') NOT NULL,
                    full_name VARCHAR(100)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS seasons (
                    season_id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(50) NOT NULL,
                    start_date DATE,
                    end_date DATE,
                    is_active BOOLEAN DEFAULT TRUE
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS crops (
                    crop_id INT AUTO_INCREMENT PRIMARY KEY,
                    crop_name VARCHAR(100) NOT NULL,
                    standard_unit_price DECIMAL(10, 2) NOT NULL,
                    days_to_harvest INT
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS farmers (
                    farmer_id INT AUTO_INCREMENT PRIMARY KEY,
                    full_name VARCHAR(100) NOT NULL,
                    contact_number VARCHAR(15),
                    address VARCHAR(255),
                    registered_date DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS fields (
                    field_id INT AUTO_INCREMENT PRIMARY KEY,
                    location_area VARCHAR(100),
                    size_acres DECIMAL(5, 2),
                    soil_type VARCHAR(50)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS cultivations (
                    cultivation_id INT AUTO_INCREMENT PRIMARY KEY,
                    farmer_id INT,                              
                    field_id INT,
                    crop_id INT,
                    season_id INT,
                    planted_date DATE,
                    expected_harvest_date DATE,
                    status ENUM('PLANTED', 'GROWING', 'READY_TO_HARVEST', 'HARVESTED') DEFAULT 'PLANTED',
                    FOREIGN KEY (farmer_id) REFERENCES farmers(farmer_id),
                    FOREIGN KEY (field_id) REFERENCES fields(field_id),
                    FOREIGN KEY (crop_id) REFERENCES crops(crop_id),
                    FOREIGN KEY (season_id) REFERENCES seasons(season_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS harvests (
                    harvest_id INT AUTO_INCREMENT PRIMARY KEY,
                    cultivation_id INT,
                    harvest_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                    quantity_kg DECIMAL(10, 2) NOT NULL,
                    quality_grade ENUM('A', 'B', 'C') NOT NULL,
                    total_payment DECIMAL(12, 2),
                    officer_id INT,
                    FOREIGN KEY (cultivation_id) REFERENCES cultivations(cultivation_id),
                    FOREIGN KEY (officer_id) REFERENCES users(user_id)
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS crop_health_logs (
                    log_id INT AUTO_INCREMENT PRIMARY KEY,
                    cultivation_id INT,
                    log_date DATE,
                    issue_description VARCHAR(255),
                    severity_level ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'),
                    action_taken VARCHAR(255),
                    FOREIGN KEY (cultivation_id) REFERENCES cultivations(cultivation_id)
                )
            """);
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS orders (
                    order_id INT AUTO_INCREMENT PRIMARY KEY,
                    buyer_user_id INT NOT NULL, 
                    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                    total_amount DECIMAL(15, 2) NOT NULL,
                    payment_status ENUM('PENDING', 'PAID', 'CANCELLED') DEFAULT 'PAID',
                    FOREIGN KEY (buyer_user_id) REFERENCES users(user_id)
                )
            """);
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS order_items (
                    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
                    order_id INT NOT NULL,
                    harvest_id INT NOT NULL,
                    sold_quantity_kg DECIMAL(10, 2) NOT NULL,
                    unit_price_at_sale DECIMAL(10, 2) NOT NULL,
                    subtotal DECIMAL(15, 2) NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES orders(order_id),
                    FOREIGN KEY (harvest_id) REFERENCES harvests(harvest_id)
                );
            """);

            System.out.println("Database 'agrosmart' initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Database Initialization Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
   
}