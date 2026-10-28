package com.queuems.repository;

import com.queuems.model.Admin;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

/**
 * Admin Repository using Spring JDBC (JdbcTemplate).
 * Executes parameterized queries against the admins table.
 */
@Repository
public class AdminRepository {

    private final JdbcTemplate jdbcTemplate;

    public AdminRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Admin> adminRowMapper = new RowMapper<>() {
        @Override
        public Admin mapRow(ResultSet rs, int rowNum) throws SQLException {
            Admin admin = new Admin();
            admin.setId(rs.getLong("id"));
            admin.setUsername(rs.getString("username"));
            admin.setPasswordHash(rs.getString("password_hash"));
            Timestamp createdTimestamp = rs.getTimestamp("created_at");
            if (createdTimestamp != null) {
                admin.setCreatedAt(createdTimestamp.toLocalDateTime());
            }
            return admin;
        }
    };

    /**
     * Finds an administrator by username using parameterized SQL query.
     */
    public Optional<Admin> findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, created_at FROM admins WHERE username = ?";
        try {
            Admin admin = jdbcTemplate.queryForObject(sql, adminRowMapper, username);
            return Optional.ofNullable(admin);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    /**
     * Finds an administrator by primary key ID.
     */
    public Optional<Admin> findById(Long id) {
        String sql = "SELECT id, username, password_hash, created_at FROM admins WHERE id = ?";
        try {
            Admin admin = jdbcTemplate.queryForObject(sql, adminRowMapper, id);
            return Optional.ofNullable(admin);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    /**
     * Counts the total number of administrators.
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM admins";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }
}
