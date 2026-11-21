package com.crmlite.domains.contact.entities;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "COMPANY")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "commercial_number", length = 50)
    private String commercialNumber;

    @Column(name = "tax_number", length = 50)
    private String taxNumber;

    @Column(name = "business_category", length = 50)
    private String businessCategory;

    @Column(name = "sic_code", length = 50)
    private String sicCode;

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "fax", length = 50)
    private String fax;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "website", length = 100)
    private String website;

    // Keep organization and creator references as IDs, consistent with Contact.
    @Column(name = "org_id", nullable = false, length = 36)
    private String orgId;

    @Column(name = "created_by", length = 36)
    private String createdBy;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CompanyAddress> companyAddresses = new ArrayList<>();

    public Company() {
    }

    @PrePersist
    protected void setCreatedAtIfMissing() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCommercialNumber() { return commercialNumber; }
    public void setCommercialNumber(String commercialNumber) { this.commercialNumber = commercialNumber; }

    public String getTaxNumber() { return taxNumber; }
    public void setTaxNumber(String taxNumber) { this.taxNumber = taxNumber; }

    public String getBusinessCategory() { return businessCategory; }
    public void setBusinessCategory(String businessCategory) { this.businessCategory = businessCategory; }

    public String getSicCode() { return sicCode; }
    public void setSicCode(String sicCode) { this.sicCode = sicCode; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFax() { return fax; }
    public void setFax(String fax) { this.fax = fax; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<CompanyAddress> getCompanyAddresses() { return companyAddresses; }

    public CompanyAddress addCompanyAddress(Address address, String branchName, String createdBy) {
        CompanyAddress companyAddress = new CompanyAddress(this, address);
        companyAddress.setBranchName(branchName);
        companyAddress.setCreatedBy(createdBy);
        addCompanyAddress(companyAddress);
        return companyAddress;
    }

    public void addCompanyAddress(CompanyAddress companyAddress) {
        if (companyAddress == null) {
            return;
        }
        companyAddress.setCompany(this);
        if (!companyAddresses.contains(companyAddress)) {
            companyAddresses.add(companyAddress);
        }
    }

    public void removeCompanyAddress(CompanyAddress companyAddress) {
        companyAddresses.remove(companyAddress);
    }
}
