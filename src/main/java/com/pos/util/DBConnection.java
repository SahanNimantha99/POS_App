package com.pos.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;

public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:db/pos.db";

    public static Connection getConnection() throws SQLException {
        try {
            // Explicitly load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found. Ensure sqlite-jdbc-3.50.3.0.jar is in lib/.", e);
        }
        Connection conn = DriverManager.getConnection(DB_URL);
        createTablesIfNotExist(conn);
        return conn;
    }

    private static void createTablesIfNotExist(Connection conn) throws SQLException {
        InputStream inputStream = DBConnection.class.getResourceAsStream("/create_tables.sql");
        if (inputStream == null) {
            throw new SQLException("Resource '/create_tables.sql' not found in src/main/resources/. Ensure the file exists and is included in the classpath.");
        }
        try (Statement stmt = conn.createStatement();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sql.append(line).append("\n");
            }
            // Split SQL statements by semicolon
            String[] statements = sql.toString().split(";");
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    try {
                        stmt.executeUpdate(trimmed);
                    } catch (SQLException e) {
                        throw new SQLException("Failed to execute SQL statement: " + trimmed + "\nError: " + e.getMessage(), e);
                    }
                }
            }
        } catch (Exception e) {
            throw new SQLException("Failed to initialize database: " + e.getMessage(), e);
        }
    }
}