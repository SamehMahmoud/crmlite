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
    private final Map<String, Object> otherContactInfo;
    private final List<String> notes;
    private final String orgId;
    private final String createdBy;
    private final Instant createdAt;
    private final AddressDTO primaryAddress;
    private final AddressDTO secondaryAddress;

    public ContactDTO(Contact contact) {
        this.id = contact.getId();
        this.firstName = contact.getFirstName();
        this.lastName = contact.getLastName();
        this.preNameTitle = contact.getPreNameTitle();
        this.gender = contact.getGender();
        this.birthDate = contact.getBirthDate();
        this.phone = contact.getPhone();
        this.email = contact.getEmail();
        this.otherContactInfo = contact.getOtherContactInfo();
        this.notes = contact.getNotes() == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(contact.getNotes()));
        this.orgId = contact.getOrgId();
        this.createdBy = contact.getCreatedBy();
        this.createdAt = contact.getCreatedAt();
        this.primaryAddress = contact.getPrimaryAddress() == null
                ? null : new AddressDTO(contact.getPrimaryAddress());
        this.secondaryAddress = contact.getSecondaryAddress() == null
                ? null : new AddressDTO(contact.getSecondaryAddress());
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPreNameTitle() { return preNameTitle; }
    public String getGender() { return gender; }
    public Instant getBirthDate() { return birthDate; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public Map<String, Object> getOtherContactInfo() { return otherContactInfo; }
    public List<String> getNotes() { return notes; }
    public String getOrgId() { return orgId; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public AddressDTO getPrimaryAddress() { return primaryAddress; }
    public AddressDTO getSecondaryAddress() { return secondaryAddress; }
}
