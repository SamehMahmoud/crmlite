package com.sameh.crm.backend.domains.organization.dto;

import java.time.Instant;

import com.sameh.crm.backend.domains.organization.entities.Organization;
import com.sameh.crm.backend.domains.organization.entities.Organization.OrgStatus;

public class OrganizationDTO {

    private String id;
    private String name;
    private String email;
    private String phone;
    private String website;
    private String address;
    private String businessCategory;
    private String country;
    private OrgStatus status;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;

    public OrganizationDTO() {
    }

    public OrganizationDTO(Organization organization) {
        this.id = organization.getId();
        this.name = organization.getName();
        this.email = organization.getEmail();
        this.phone = organization.getPhone();
        this.website = organization.getWebsite();
        this.address = organization.getAddress();
        this.businessCategory = organization.getBusinessCategory();
        this.country = organization.getCountry();
        this.status = organization.getStatus();
        this.createdAt = organization.getCreatedAt();
        this.updatedAt = organization.getUpdatedAt();
        this.createdBy = organization.getCreatedBy();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getBusinessCategory() { return businessCategory; }
    public void setBusinessCategory(String businessCategory) { this.businessCategory = businessCategory; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public OrgStatus getStatus() { return status; }
    public void setStatus(OrgStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
