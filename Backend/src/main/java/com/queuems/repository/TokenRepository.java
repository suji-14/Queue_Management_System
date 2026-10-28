package com.queuems.repository;

import com.queuems.model.Token;
import com.queuems.model.TokenStatus;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Token Repository using Spring JDBC (JdbcTemplate).
 * Executes parameterized queries against the tokens table.
 */
@Repository
public class TokenRepository {

    private final JdbcTemplate jdbcTemplate;

    public TokenRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Token> tokenRowMapper = new RowMapper<>() {
        @Override
        public Token mapRow(ResultSet rs, int rowNum) throws SQLException {
            Token token = new Token();
            token.setTokenId(rs.getLong("token_id"));
            token.setCustomerName(rs.getString("customer_name"));
            token.setPhoneNumber(rs.getString("phone_number"));
            token.setStatus(TokenStatus.fromString(rs.getString("status")));
            token.setAccessToken(rs.getString("access_token"));

            Timestamp createdTs = rs.getTimestamp("created_at");
            if (createdTs != null) {
                token.setCreatedAt(createdTs.toLocalDateTime());
            }

            Timestamp updatedTs = rs.getTimestamp("updated_at");
            if (updatedTs != null) {
                token.setUpdatedAt(updatedTs.toLocalDateTime());
            }

            return token;
        }
    };

    /**
     * Inserts a new customer token and retrieves the generated primary key token_id.
     */
    public Token create(Token token) {
        String sql = "INSERT INTO tokens (customer_name, phone_number, status, access_token, created_at, updated_at) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        token.setCreatedAt(now);
        token.setUpdatedAt(now);

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, token.getCustomerName());
            ps.setString(2, token.getPhoneNumber());
            ps.setString(3, token.getStatus().name());
            ps.setString(4, token.getAccessToken());
            ps.setTimestamp(5, Timestamp.valueOf(token.getCreatedAt()));
            ps.setTimestamp(6, Timestamp.valueOf(token.getUpdatedAt()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            token.setTokenId(key.longValue());
        }
        return token;
    }

    /**
     * Finds a token by primary key token_id.
     */
    public Optional<Token> findById(Long tokenId) {
        String sql = "SELECT token_id, customer_name, phone_number, status, access_token, created_at, updated_at "
                   + "FROM tokens WHERE token_id = ?";
        try {
            Token token = jdbcTemplate.queryForObject(sql, tokenRowMapper, tokenId);
            return Optional.ofNullable(token);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    /**
     * Finds a token by its unique access token (for customer ownership verification).
     */
    public Optional<Token> findByAccessToken(String accessToken) {
        String sql = "SELECT token_id, customer_name, phone_number, status, access_token, created_at, updated_at "
                   + "FROM tokens WHERE access_token = ?";
        try {
            Token token = jdbcTemplate.queryForObject(sql, tokenRowMapper, accessToken);
            return Optional.ofNullable(token);
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    /**
     * Retrieves all tokens in the system, ordered by token_id descending.
     */
    public List<Token> findAll() {
        String sql = "SELECT token_id, customer_name, phone_number, status, access_token, created_at, updated_at "
                   + "FROM tokens ORDER BY token_id DESC";
        return jdbcTemplate.query(sql, tokenRowMapper);
    }

    /**
     * Retrieves the active queue (WAITING and IN_PROGRESS) in ascending token order.
     */
    public List<Token> findActiveQueue() {
        String sql = "SELECT token_id, customer_name, phone_number, status, access_token, created_at, updated_at "
                   + "FROM tokens WHERE status IN ('WAITING', 'IN_PROGRESS') ORDER BY token_id ASC";
        return jdbcTemplate.query(sql, tokenRowMapper);
    }

    /**
     * Counts how many customers are ahead in the queue.
     * Counts all WAITING tokens with a lower token_id, plus 1 if there is currently an IN_PROGRESS token.
     */
    public int countWaitingTokensAhead(Long tokenId) {
        String sql = "SELECT COUNT(*) FROM tokens WHERE status = 'WAITING' AND token_id < ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tokenId);
        return count != null ? count : 0;
    }

    /**
     * Checks if any token is currently IN_PROGRESS.
     */
    public boolean hasTokenInProgress() {
        String sql = "SELECT COUNT(*) FROM tokens WHERE status = 'IN_PROGRESS'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null && count > 0;
    }

    /**
     * Updates the status of a token.
     */
    public boolean updateStatus(Long tokenId, TokenStatus newStatus) {
        String sql = "UPDATE tokens SET status = ?, updated_at = NOW() WHERE token_id = ?";
        int rows = jdbcTemplate.update(sql, newStatus.name(), tokenId);
        return rows > 0;
    }
}
