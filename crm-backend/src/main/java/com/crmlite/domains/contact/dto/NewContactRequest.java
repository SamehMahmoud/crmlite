package com.crmlite.domains.contact.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class NewContactRequest {

    @Size(max = 50, message = "First name can't exceed 50 characters")
    private String firstName;

    @NotBlank(message = "Last name can't be blank")
    @Size(max = 50, message = "Last name can't exceed 50 characters")
    private String lastName;

    @Size(max = 20, message = "Name title can't exceed 20 characters")
    private String preNameTitle;

    @Size(max = 5, message = "Gender can't exceed 5 characters")
    private String gender;

    private Instant birthDate;

    @Size(max = 40, message = "Phone can't exceed 40 characters")
    private String phone;

    @Email(message = "Invalid contact email")
    @Size(max = 100, message = "Email can't exceed 100 characters")
    private String email;

    private Map<String, Object> otherContactInfo;

    private List<String> notes = new ArrayList<>();

    @Valid
    private AddressRequest primaryAddress;

    @Valid
    private AddressRequest secondaryAddress;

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

    public AddressRequest getPrimaryAddress() { return primaryAddress; }
    public void setPrimaryAddress(AddressRequest primaryAddress) { this.primaryAddress = primaryAddress; }

    public AddressRequest getSecondaryAddress() { return secondaryAddress; }
    public void setSecondaryAddress(AddressRequest secondaryAddress) { this.secondaryAddress = secondaryAddress; }
}
