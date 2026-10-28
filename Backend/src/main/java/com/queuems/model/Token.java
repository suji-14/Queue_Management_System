package com.queuems.model;

import java.time.LocalDateTime;

/**
 * Token Entity Model.
 * Represents a customer queue record in the MySQL tokens table.
 */
public class Token {
    private Long tokenId;
    private String customerName;
    private String phoneNumber;
    private TokenStatus status;
    private String accessToken;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Token() {
    }

    public Token(Long tokenId, String customerName, String phoneNumber, TokenStatus status,
                 String accessToken, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.tokenId = tokenId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.accessToken = accessToken;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getTokenId() {
        return tokenId;
    }

    public void setTokenId(Long tokenId) {
        this.tokenId = tokenId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
