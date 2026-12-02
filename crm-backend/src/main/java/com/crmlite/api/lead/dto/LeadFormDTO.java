package com.crmlite.api.lead.dto;

import java.time.Instant;
import java.util.List;

import com.crmlite.api.lead.entities.LeadForm;
import com.crmlite.api.lead.entities.LeadFormField;

public class LeadFormDTO {

    private String id;
    private String formName;
    private String title;
    private String orgId;
    private List<LeadFormField> fields;
    private boolean active;
    private String createdBy;
    private Instant createdAt;
    private Instant expiresAt;

    public LeadFormDTO() {
    }

    public LeadFormDTO(LeadForm leadForm) {
        this.id = leadForm.getId();
        this.formName = leadForm.getFormName();
        this.title = leadForm.getTitle();
        this.orgId = leadForm.getOrgId();
        this.fields = leadForm.getFields();
        this.active = leadForm.isActive();
        this.createdBy = leadForm.getCreatedBy();
        this.createdAt = leadForm.getCreatedAt();
        this.expiresAt = leadForm.getExpiresAt();
    }

    public LeadFormDTO(LeadFormRequest request) {
        this.formName = request.getFormName();
        this.title = request.getTitle();
        this.fields = request.getFields();
        this.active = request.isActive();
        this.expiresAt = request.getExpiresAt();
    }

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public List<LeadFormField> getFields() {
        return fields;
    }

    public void setFields(List<LeadFormField> fields) {
        this.fields = fields;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
