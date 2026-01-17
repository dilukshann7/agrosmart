
package Database;

import java.sql.*;

public class Connection {
    public static java.sql.Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/agrosmart", "root", "");
    }
    public static void initialize() {
        try (java.sql.Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/agrosmart", "root", "");
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS agrosmart");
            stmt.executeUpdate("USE agrosmart");
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100),
                    username VARCHAR(50) UNIQUE,
                    password VARCHAR(100),
                )
            """);
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS crops (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100),
                    growth_days INT
                )
            """);
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS plots (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100),
                    area DECIMAL(10,2),
                    farmer_id INT,
                    FOREIGN KEY (farmer_id) REFERENCES users(id)
                )
            """);
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS plantings (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    plot_id INT,
                    crop_id INT,
                    plant_date DATE,
                    harvest_date DATE,
                    status VARCHAR(20) DEFAULT 'PLANTED',
                    FOREIGN KEY (plot_id) REFERENCES plots(id),
                    FOREIGN KEY (crop_id) REFERENCES crops(id)
                )
            """);
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS inspections (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    planting_id INT,
                    officer_id INT,
                    disease VARCHAR(100),
                    severity VARCHAR(20),
                    inspection_date DATE,
                    treatment VARCHAR(200),
                    FOREIGN KEY (planting_id) REFERENCES plantings(id),
                    FOREIGN KEY (officer_id) REFERENCES users(id)
                )
            """);
            
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS harvests (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    planting_id INT,
                    harvest_date DATE,
                    weight DECIMAL(10,2),
                    quality VARCHAR(10),
                    FOREIGN KEY (planting_id) REFERENCES plantings(id)
                )
            """);
            
            System.out.println("Database ready.");
        } catch (SQLException e) {
            System.out.println("DB Error: " + e.getMessage());
        }
    }
}
