package com.emailsender.model;

import java.util.ArrayList;
import java.util.List;

public class EmailSummary {
    private int totalCount = 0;
    private int successCount = 0;
    private int failureCount = 0;
    private List<EmailStatus> details = new ArrayList<>();

    public void addStatus(EmailStatus status) {
        this.details.add(status);
        this.totalCount++;
        if ("SUCCESS".equals(status.getStatus())) {
            this.successCount++;
        } else {
            this.failureCount++;
        }
    }

    // Getters and setters
    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public void setFailureCount(int failureCount) {
        this.failureCount = failureCount;
    }

    public List<EmailStatus> getDetails() {
        return details;
    }

    public void setDetails(List<EmailStatus> details) {
        this.details = details;
    }
}
