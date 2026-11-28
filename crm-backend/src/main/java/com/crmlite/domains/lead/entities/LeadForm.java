package com.crmlite.domains.lead.entities;

import java.time.Instant;
import java.util.List;

public class LeadForm {

    private String id;
    private String formName;
    private String orgId;
    private List<LeadFormField> fields;
    private boolean active;

    private String createdBy;
    private Instant createdAt;
    private Instant expiriesAt;
    
    
    

    
    
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getFormName() {
        return formName;
    }
    public void setFormName(String formName) {
        this.formName = formName;
    }
    public String getOrgId() {
        return orgId;
    }
    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }
    public String getCreatedBy() {
        return createdBy;
    }
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    public Instant getExpiriesAt() {
        return expiriesAt;
    }
    public void setExpiriesAt(Instant expiriesAt) {
        this.expiriesAt = expiriesAt;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    public List<LeadFormField> getFields() {
        return fields;
    }
    public void setFields(List<LeadFormField> fields) {
        this.fields = fields;
    }

    

}
