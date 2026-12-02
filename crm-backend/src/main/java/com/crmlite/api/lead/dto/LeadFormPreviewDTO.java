package com.crmlite.api.lead.dto;

import java.time.Instant;

public class LeadFormPreviewDTO {

    private String formId;
    private String formName;
    private boolean active;
    private String createdByUserId;
    private String createdByUsername;
    private Instant expirationDate;
    private long leadGenerationCount;
    private String url;

    public LeadFormPreviewDTO() {
    }

    public LeadFormPreviewDTO(
            String formId,
            String formName,
            boolean active,
            String createdByUserId,
            String createdByUsername,
            Instant expirationDate,
            long leadGenerationCount
    ) {
        this(formId, formName, active, createdByUserId, createdByUsername, expirationDate, leadGenerationCount, null);
    }

    public LeadFormPreviewDTO(
            String formId,
            String formName,
            boolean active,
            String createdByUserId,
            String createdByUsername,
            Instant expirationDate,
            long leadGenerationCount,
            String url
    ) {
        this.formId = formId;
        this.formName = formName;
        this.active = active;
        this.createdByUserId = createdByUserId;
        this.createdByUsername = createdByUsername;
        this.expirationDate = expirationDate;
        this.leadGenerationCount = leadGenerationCount;
        this.url = url;
    }

    public String getFormId() {
        return formId;
    }

    public void setFormId(String formId) {
        this.formId = formId;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(String createdByUserId) {
        this.createdByUserId = createdByUserId;
    }

    public String getCreatedByUsername() {
        return createdByUsername;
    }

    public void setCreatedByUsername(String createdByUsername) {
        this.createdByUsername = createdByUsername;
    }

    public Instant getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(Instant expirationDate) {
        this.expirationDate = expirationDate;
    }

    public long getLeadGenerationCount() {
        return leadGenerationCount;
    }

    public void setLeadGenerationCount(long leadGenerationCount) {
        this.leadGenerationCount = leadGenerationCount;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
