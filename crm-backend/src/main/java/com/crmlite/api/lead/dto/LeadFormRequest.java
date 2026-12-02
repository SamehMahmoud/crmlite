package com.crmlite.api.lead.dto;

import java.time.Instant;
import java.util.List;

import com.crmlite.api.lead.entities.LeadFormField;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class LeadFormRequest {

    @NotBlank(message = "Form name can't be blank")
    @Size(max = 50, message = "Form name can't exceed 50 characters")
    private String formName;

    @NotBlank(message = "Form title can't be blank")
    @Size(max = 50, message = "Form title can't exceed 50 characters")
    private String title;

    @NotEmpty(message = "At least one form field is required")
    @Valid
    private List<LeadFormField> fields;

    private boolean active;

    @Future(message = "Expiry time must be in the future")
    private Instant expiresAt;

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

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}