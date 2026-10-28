package com.queuems.dao;

import com.queuems.config.DatabaseConnection;
import com.queuems.model.Token;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Queue Data Access Object (DAO)
 * Handles all database operations (CRUD & FIFO queue processing) using JDBC.
 */
public class QueueDAO {

    /**
     * Determines the next sequential token number.
     * Counts sequential tokens for the current day starting from 1.
     */
    public synchronized int getNextTokenNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(token_number), 0) + 1 AS next_num FROM queue WHERE DATE(created_time) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("next_num");
            }
        }
        return 1;
    }

    /**
     * Generates and stores a new customer token in the database.
     */
    public Token generateToken(String customerName, String serviceType) throws SQLException {
        int nextTokenNum = getNextTokenNumber();
        if (customerName == null || customerName.trim().isEmpty()) {
            customerName = "Guest " + nextTokenNum;
        }
        if (serviceType == null || serviceType.trim().isEmpty()) {
            serviceType = "General Service";
        }

        String sql = "INSERT INTO queue (token_number, customer_name, service_type, queue_status, counter_number, created_time) "
                   + "VALUES (?, ?, ?, 'Waiting', 1, NOW())";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, nextTokenNum);
            ps.setString(2, customerName.trim());
            ps.setString(3, serviceType.trim());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        return getTokenById(id);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Retrieves a single token by its primary key ID.
     */
    public Token getTokenById(int id) throws SQLException {
        String sql = "SELECT * FROM queue WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToToken(rs);
                }
            }
        }
        return null;
    }

    /**
     * Retrieves all tokens, optionally filtered by status.
     */
    public List<Token> getAllTokens(String statusFilter) throws SQLException {
        List<Token> list = new ArrayList<>();
        String sql = (statusFilter == null || statusFilter.trim().isEmpty() || statusFilter.equalsIgnoreCase("ALL"))
                ? "SELECT * FROM queue ORDER BY id DESC"
                : "SELECT * FROM queue WHERE queue_status = ? ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (sql.contains("?")) {
                ps.setString(1, statusFilter.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToToken(rs));
                }
            }
        }
        return list;
    }

    /**
     * Retrieves all tokens that are currently in the 'Waiting' queue (FIFO order).
     */
    public List<Token> getWaitingTokens() throws SQLException {
        return getAllTokens("Waiting");
    }

    /**
     * Retrieves the token currently being served at a specific counter.
     */
    public Token getCurrentServingToken(int counterNumber) throws SQLException {
        String sql = "SELECT * FROM queue WHERE queue_status = 'Serving' AND counter_number = ? ORDER BY served_time DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, counterNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToToken(rs);
                }
            }
        }
        return null;
    }

    /**
     * Administrative Action: Call Next Token.
     * Follows strict First-In, First-Out (FIFO) queue order.
     * 1. Completes any token currently being served at this counter.
     * 2. Finds the oldest waiting token.
     * 3. Changes its status to 'Serving' and assigns it to this counter.
     */
    public synchronized Token callNextToken(int counterNumber) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Mark existing serving token at this counter as Completed
                String completeCurrentSql = "UPDATE queue SET queue_status = 'Completed', completed_time = NOW() "
                                          + "WHERE queue_status = 'Serving' AND counter_number = ?";
                try (PreparedStatement psComp = conn.prepareStatement(completeCurrentSql)) {
                    psComp.setInt(1, counterNumber);
                    psComp.executeUpdate();
                }

                // 2. Select the oldest waiting token (FIFO)
                String findNextSql = "SELECT id FROM queue WHERE queue_status = 'Waiting' ORDER BY id ASC LIMIT 1 FOR UPDATE";
                int nextId = -1;
                try (PreparedStatement psFind = conn.prepareStatement(findNextSql);
                     ResultSet rs = psFind.executeQuery()) {
                    if (rs.next()) {
                        nextId = rs.getInt("id");
                    }
                }

                if (nextId == -1) {
                    conn.commit();
                    return null; // No waiting tokens in queue
                }

                // 3. Update the chosen token to 'Serving'
                String updateServingSql = "UPDATE queue SET queue_status = 'Serving', counter_number = ?, served_time = NOW() WHERE id = ?";
                try (PreparedStatement psServe = conn.prepareStatement(updateServingSql)) {
                    psServe.setInt(1, counterNumber);
                    psServe.setInt(2, nextId);
                    psServe.executeUpdate();
                }

                conn.commit();
                return getTokenById(nextId);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Marks a specific token as Completed.
     */
    public boolean completeToken(int tokenId) throws SQLException {
        String sql = "UPDATE queue SET queue_status = 'Completed', completed_time = NOW() WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tokenId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Marks a specific token as Cancelled / Skipped.
     */
    public boolean cancelToken(int tokenId) throws SQLException {
        String sql = "UPDATE queue SET queue_status = 'Cancelled', completed_time = NOW() WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tokenId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Calculates statistical summary of queue operations.
     */
    public Map<String, Integer> getQueueStatistics() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", 0);
        stats.put("waiting", 0);
        stats.put("serving", 0);
        stats.put("completed", 0);
        stats.put("cancelled", 0);

        String sql = "SELECT queue_status, COUNT(*) as cnt FROM queue WHERE DATE(created_time) = CURDATE() GROUP BY queue_status";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int total = 0;
            while (rs.next()) {
                String status = rs.getString("queue_status").toLowerCase();
                int count = rs.getInt("cnt");
                stats.put(status, count);
                total += count;
            }
            stats.put("total", total);
        }
        return stats;
    }

    /**
     * Maps a JDBC ResultSet row to a Token model object.
     */
    private Token mapRowToToken(ResultSet rs) throws SQLException {
        return new Token(
                rs.getInt("id"),
                rs.getInt("token_number"),
                rs.getString("customer_name"),
                rs.getString("service_type"),
                rs.getString("queue_status"),
                rs.getInt("counter_number"),
                rs.getTimestamp("created_time"),
                rs.getTimestamp("served_time"),
                rs.getTimestamp("completed_time")
        );
    }
}
