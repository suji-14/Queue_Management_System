package com.queuems.model;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

/**
 * Token Entity Model
 * Represents a customer queue token in the Queue Management System.
 */
public class Token {
    private int id;
    private int tokenNumber;
    private String customerName;
    private String serviceType;
    private String queueStatus; // "Waiting", "Serving", "Completed", "Cancelled"
    private int counterNumber;
    private Timestamp createdTime;
    private Timestamp servedTime;
    private Timestamp completedTime;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Token() {
    }

    public Token(int id, int tokenNumber, String customerName, String serviceType,
                 String queueStatus, int counterNumber, Timestamp createdTime,
                 Timestamp servedTime, Timestamp completedTime) {
        this.id = id;
        this.tokenNumber = tokenNumber;
        this.customerName = customerName;
        this.serviceType = serviceType;
        this.queueStatus = queueStatus;
        this.counterNumber = counterNumber;
        this.createdTime = createdTime;
        this.servedTime = servedTime;
        this.completedTime = completedTime;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(int tokenNumber) { this.tokenNumber = tokenNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getQueueStatus() { return queueStatus; }
    public void setQueueStatus(String queueStatus) { this.queueStatus = queueStatus; }

    public int getCounterNumber() { return counterNumber; }
    public void setCounterNumber(int counterNumber) { this.counterNumber = counterNumber; }

    public Timestamp getCreatedTime() { return createdTime; }
    public void setCreatedTime(Timestamp createdTime) { this.createdTime = createdTime; }

    public Timestamp getServedTime() { return servedTime; }
    public void setServedTime(Timestamp servedTime) { this.servedTime = servedTime; }

    public Timestamp getCompletedTime() { return completedTime; }
    public void setCompletedTime(Timestamp completedTime) { this.completedTime = completedTime; }

    /**
     * Converts the Token object into a JSON string.
     * Pure Java implementation with no external JSON library dependencies.
     */
    public String toJson() {
        return "{"
                + "\"id\":" + id + ","
                + "\"tokenNumber\":" + tokenNumber + ","
                + "\"customerName\":\"" + escapeJson(customerName != null ? customerName : "Guest") + "\","
                + "\"serviceType\":\"" + escapeJson(serviceType != null ? serviceType : "") + "\","
                + "\"queueStatus\":\"" + escapeJson(queueStatus != null ? queueStatus : "Waiting") + "\","
                + "\"counterNumber\":" + counterNumber + ","
                + "\"createdTime\":" + (createdTime != null ? "\"" + createdTime.toLocalDateTime().format(FORMATTER) + "\"" : "null") + ","
                + "\"servedTime\":" + (servedTime != null ? "\"" + servedTime.toLocalDateTime().format(FORMATTER) + "\"" : "null") + ","
                + "\"completedTime\":" + (completedTime != null ? "\"" + completedTime.toLocalDateTime().format(FORMATTER) + "\"" : "null")
                + "}";
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
