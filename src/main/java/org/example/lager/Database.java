package org.example.lager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {

    private static final String DB_URL = "jdbc:sqlite:database.db";

    private Database() {
    }

    public static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(SqlQueries.ENABLE_FOREIGN_KEYS);
        }
        return conn;
    }

    public static void initialize() {
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(SqlQueries.CREATE_STORAGE_TABLE);
            stmt.execute(SqlQueries.CREATE_ITEM_TABLE);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
}
