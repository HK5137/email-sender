package com.emailsender.model;

import java.time.LocalDateTime;

public class EmailStatus {
    private String email;
    private String status; // "SUCCESS" or "FAILED"
    private String errorMessage;
    private LocalDateTime timestamp;

    public EmailStatus(String email, String status, String errorMessage) {
        this.email = email;
        this.status = status;
        this.errorMessage = errorMessage;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
