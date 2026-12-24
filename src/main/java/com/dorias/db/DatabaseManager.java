package com.dorias.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:dorias.db";

    public DatabaseManager() {
        initialize();
    }

    private void initialize() {
        String createTable = """
                CREATE TABLE IF NOT EXISTS players (
                    user_id TEXT PRIMARY KEY,
                    balance INTEGER NOT NULL DEFAULT 1000,
                    last_work_epoch INTEGER NOT NULL DEFAULT 0
                );
                """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTable);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize SQLite database", e);
        }
    }

    public void ensurePlayerExists(String userId) {
        String sql = "INSERT OR IGNORE INTO players (user_id, balance, last_work_epoch) VALUES (?, 1000, 0);";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to ensure player exists: " + userId, e);
        }
    }

    public long getBalance(String userId) {
        ensurePlayerExists(userId);
        String sql = "SELECT balance FROM players WHERE user_id = ?;";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("balance") : 1000L;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch balance for: " + userId, e);
        }
    }

    public void addBalance(String userId, long amount) {
        ensurePlayerExists(userId);
        String sql = "UPDATE players SET balance = balance + ? WHERE user_id = ?;";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, amount);
            ps.setString(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update balance for: " + userId, e);
        }
    }

    public long getLastWorkEpoch(String userId) {
            ensurePlayerExists(userId);
            String sql = "SELECT last_work_epoch FROM players WHERE user_id = ?;";
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getLong("last_work_epoch") : 0L;
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to fetch last_work_epoch for: " + userId, e);
            }
        }

        public void setLastWorkEpoch(String userId, long epochSeconds) {
            ensurePlayerExists(userId);
            String sql = "UPDATE players SET last_work_epoch = ? WHERE user_id = ?;";
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, epochSeconds);
                ps.setString(2, userId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to update last_work_epoch for: " + userId, e);
            }
        }
}
