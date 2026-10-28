package com.queuems.dto;

import com.queuems.model.Token;
import com.queuems.model.TokenStatus;

import java.time.LocalDateTime;

public class TokenResponse {
    private Long tokenId;
    private String customerName;
    private String phoneNumber;
    private TokenStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String accessToken;

    public TokenResponse() {
    }

    public TokenResponse(Long tokenId, String customerName, String phoneNumber,
                         TokenStatus status, LocalDateTime createdAt,
                         LocalDateTime updatedAt, String accessToken) {
        this.tokenId = tokenId;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.accessToken = accessToken;
    }

    public static TokenResponse fromEntity(Token token, boolean includeAccessToken) {
        if (token == null) return null;
        return new TokenResponse(
                token.getTokenId(),
                token.getCustomerName(),
                token.getPhoneNumber(),
                token.getStatus(),
                token.getCreatedAt(),
                token.getUpdatedAt(),
                includeAccessToken ? token.getAccessToken() : null
        );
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

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}
