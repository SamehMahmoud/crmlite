package com.crmlite.domains.contact.dto;

import java.time.Instant;

import com.crmlite.domains.contact.entities.Company;

public class CompanyDTO {

    private final String id;
    private final String name;
    private final String commercialNumber;
    private final String taxNumber;
    private final String businessCategory;
    private final String sicCode;
    private final String phone;
    private final String fax;
    private final String email;
    private final String website;
    private final String orgId;
    private final String createdBy;
    private final Instant createdAt;

    public CompanyDTO(Company company) {
        this.id = company.getId();
        this.name = company.getName();
        this.commercialNumber = company.getCommercialNumber();
        this.taxNumber = company.getTaxNumber();
        this.businessCategory = company.getBusinessCategory();
        this.sicCode = company.getSicCode();
        this.phone = company.getPhone();
        this.fax = company.getFax();
        this.email = company.getEmail();
        this.website = company.getWebsite();
        this.orgId = company.getOrgId();
        this.createdBy = company.getCreatedBy();
        this.createdAt = company.getCreatedAt();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCommercialNumber() { return commercialNumber; }
    public String getTaxNumber() { return taxNumber; }
    public String getBusinessCategory() { return businessCategory; }
    public String getSicCode() { return sicCode; }
    public String getPhone() { return phone; }
    public String getFax() { return fax; }
    public String getEmail() { return email; }
    public String getWebsite() { return website; }
    public String getOrgId() { return orgId; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
