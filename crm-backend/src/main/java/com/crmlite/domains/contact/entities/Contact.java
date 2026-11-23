package com.crmlite.domains.contact.entities;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "CONTACT")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "pre_name_title", length = 20)
    private String preNameTitle;

    @Column(name = "gender", length = 5)
    private String gender;

    @Column(name = "birth_date", columnDefinition = "timestamptz")
    private Instant birthDate;

    @Column(name = "phone", length = 40)
    private String phone;

    @Column(name = "email", length = 100)
    private String email;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "other_contact_info", columnDefinition = "jsonb")
    private Map<String, Object> otherContactInfo;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "notes", nullable = false, columnDefinition = "text[]")
    private List<String> notes = new ArrayList<>();

    @Column(name = "org_id", nullable = false, length = 36)
    private String orgId;

    // Keep the user reference as an ID; it is intentionally not a User association.
    @Column(name = "created_by", length = 36)
    private String createdBy;

    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "primary_address_id")
    private Address primaryAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "secondary_address_id")
    private Address secondaryAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name="job_title", length = 100)
    private String jobTitle;


    public Contact() {
    }

    @PrePersist
    protected void setCreatedAtIfMissing() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPreNameTitle() { return preNameTitle; }
    public void setPreNameTitle(String preNameTitle) { this.preNameTitle = preNameTitle; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Instant getBirthDate() { return birthDate; }
    public void setBirthDate(Instant birthDate) { this.birthDate = birthDate; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Map<String, Object> getOtherContactInfo() { return otherContactInfo; }
    public void setOtherContactInfo(Map<String, Object> otherContactInfo) { this.otherContactInfo = otherContactInfo; }

    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) {
        this.notes = notes == null ? new ArrayList<>() : new ArrayList<>(notes);
    }

    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Address getPrimaryAddress() { return primaryAddress; }
    public void setPrimaryAddress(Address primaryAddress) { this.primaryAddress = primaryAddress; }

    public Address getSecondaryAddress() { return secondaryAddress; }
    public void setSecondaryAddress(Address secondaryAddress) { this.secondaryAddress = secondaryAddress; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }
}
