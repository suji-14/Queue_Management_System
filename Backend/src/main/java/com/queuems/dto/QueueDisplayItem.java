package com.queuems.dto;

import com.queuems.model.TokenStatus;

public class QueueDisplayItem {
    private Long tokenId;
    private TokenStatus status;
    private int queuePosition;
    private String maskedCustomerName;

    public QueueDisplayItem() {
    }

    public QueueDisplayItem(Long tokenId, TokenStatus status, int queuePosition, String maskedCustomerName) {
        this.tokenId = tokenId;
        this.status = status;
        this.queuePosition = queuePosition;
        this.maskedCustomerName = maskedCustomerName;
    }

    public Long getTokenId() {
        return tokenId;
    }

    public void setTokenId(Long tokenId) {
        this.tokenId = tokenId;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }

    public int getQueuePosition() {
        return queuePosition;
    }

    public void setQueuePosition(int queuePosition) {
        this.queuePosition = queuePosition;
    }

    public String getMaskedCustomerName() {
        return maskedCustomerName;
    }

    public void setMaskedCustomerName(String maskedCustomerName) {
        this.maskedCustomerName = maskedCustomerName;
    }
}
