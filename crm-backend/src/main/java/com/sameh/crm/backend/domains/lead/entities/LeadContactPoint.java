package com.sameh.crm.backend.domains.lead.entities;

import java.time.Instant;

public class LeadContactPoint {

    private String id;

    private String leadId;

    private String type;

    private String contactValue;

    private String normalizedValue;

    private Instant createdAt;

    private String createdBy;

    public LeadContactPoint() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLeadId() { return leadId; }
    public void setLeadId(String leadId) { this.leadId = leadId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getContactValue() { return contactValue; }
    public void setContactValue(String contactValue) { this.contactValue = contactValue; }

    public String getNormalizedValue() { return normalizedValue; }
    public void setNormalizedValue(String normalizedValue) { this.normalizedValue = normalizedValue; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
