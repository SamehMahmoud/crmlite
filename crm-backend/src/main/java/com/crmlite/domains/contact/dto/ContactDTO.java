package com.crmlite.domains.contact.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.crmlite.domains.contact.entities.Contact;
public class ContactDTO {

    private final String id;
    private final String firstName;
    private final String lastName;
    private final String preNameTitle;
    private final String gender;
    private final Instant birthDate;
    private final String phone;
    private final String email;
    private final String companyId;
    private final String companyName;
    private final String jobTitle;
    private final Map<String, Object> otherContactInfo;
    private final List<String> notes;
    private final String orgId;
    private final String createdBy;
    private final String createdByUserId;
    private final String createdByUsername;
    private final Instant createdAt;

    public ContactDTO(Contact contact) {
        this(contact, null);
    }

    public ContactDTO(Contact contact, String createdByUsername) {
        this.id = contact.getId();
        this.firstName = contact.getFirstName();
        this.lastName = contact.getLastName();
        this.preNameTitle = contact.getPreNameTitle();
        this.gender = contact.getGender();
        this.birthDate = contact.getBirthDate();
        this.phone = contact.getPhone();
        this.email = contact.getEmail();
        this.companyId = contact.getCompany() == null ? null : contact.getCompany().getId();
        this.companyName = contact.getCompany() == null ? null : contact.getCompany().getName();
        this.otherContactInfo = contact.getOtherContactInfo();
        this.notes = contact.getNotes() == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(contact.getNotes()));
        this.orgId = contact.getOrgId();
        this.createdBy = contact.getCreatedBy();
        this.createdByUserId = contact.getCreatedBy();
        this.createdByUsername = createdByUsername;
        this.createdAt = contact.getCreatedAt();
        this.jobTitle = contact.getJobTitle();
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPreNameTitle() { return preNameTitle; }
    public String getGender() { return gender; }
    public Instant getBirthDate() { return birthDate; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public Map<String, Object> getOtherContactInfo() { return otherContactInfo; }
    public List<String> getNotes() { return notes; }
    public String getOrgId() { return orgId; }
    public String getCreatedBy() { return createdBy; }
    public String getCreatedByUserId() { return createdByUserId; }
    public String getCreatedByUsername() { return createdByUsername; }
    public Instant getCreatedAt() { return createdAt; }
    public String getJobTitle() {
        return jobTitle;
    }
}
