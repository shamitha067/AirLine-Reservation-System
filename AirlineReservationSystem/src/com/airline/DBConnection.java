package com.airline;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Database connection details
    private static final String URL = "jdbc:mysql://localhost:3306/airline_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Shamitha@1009";

    // Method to establish and return a database connection
    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL JDBC driver (optional for modern versions, but good practice)
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Please add it to your project.");
            e.printStackTrace();
        }

        // Return a valid connection
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
