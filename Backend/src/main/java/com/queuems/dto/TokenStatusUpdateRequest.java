package com.queuems.dto;

import jakarta.validation.constraints.NotBlank;

public class TokenStatusUpdateRequest {

    @NotBlank(message = "Status cannot be empty")
    private String status;

    public TokenStatusUpdateRequest() {
    }

    public TokenStatusUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
