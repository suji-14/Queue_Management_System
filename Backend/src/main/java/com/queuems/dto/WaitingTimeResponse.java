package com.queuems.dto;

import com.queuems.model.TokenStatus;

public class WaitingTimeResponse {
    private Long tokenId;
    private TokenStatus status;
    private int customersAhead;
    private int estimatedServiceTimePerCustomerMinutes;
    private int estimatedWaitTimeMinutes;
    private String statusMessage;
    private String disclaimer;

    public WaitingTimeResponse() {
    }

    public WaitingTimeResponse(Long tokenId, TokenStatus status, int customersAhead,
                               int estimatedServiceTimePerCustomerMinutes, int estimatedWaitTimeMinutes,
                               String statusMessage, String disclaimer) {
        this.tokenId = tokenId;
        this.status = status;
        this.customersAhead = customersAhead;
        this.estimatedServiceTimePerCustomerMinutes = estimatedServiceTimePerCustomerMinutes;
        this.estimatedWaitTimeMinutes = estimatedWaitTimeMinutes;
        this.statusMessage = statusMessage;
        this.disclaimer = disclaimer;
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

    public int getCustomersAhead() {
        return customersAhead;
    }

    public void setCustomersAhead(int customersAhead) {
        this.customersAhead = customersAhead;
    }

    public int getEstimatedServiceTimePerCustomerMinutes() {
        return estimatedServiceTimePerCustomerMinutes;
    }

    public void setEstimatedServiceTimePerCustomerMinutes(int estimatedServiceTimePerCustomerMinutes) {
        this.estimatedServiceTimePerCustomerMinutes = estimatedServiceTimePerCustomerMinutes;
    }

    public int getEstimatedWaitTimeMinutes() {
        return estimatedWaitTimeMinutes;
    }

    public void setEstimatedWaitTimeMinutes(int estimatedWaitTimeMinutes) {
        this.estimatedWaitTimeMinutes = estimatedWaitTimeMinutes;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public String getDisclaimer() {
        return disclaimer;
    }

    public void setDisclaimer(String disclaimer) {
        this.disclaimer = disclaimer;
    }
}
