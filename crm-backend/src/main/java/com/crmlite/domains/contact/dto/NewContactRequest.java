package com.crmlite.domains.contact.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

    @Size(max = 100, message = "Job title can't exceed 100 characters")
    private String jobTitle;

    @Size(max = 7, message = "Gender can't exceed 7 characters")
    private String gender;

    private Instant birthDate;

    @Size(max = 40, message = "Phone can't exceed 40 characters")
    private String phone;

    @Email(message = "Invalid contact email")
    @Size(max = 100, message = "Email can't exceed 100 characters")
    private String email;

    @Size(max = 36, message = "Company ID can't exceed 36 characters")
    private String companyId;

    private Map<String, Object> otherContactInfo;

    private List<String> notes = new ArrayList<>();

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPreNameTitle() { return preNameTitle; }
    public void setPreNameTitle(String preNameTitle) { this.preNameTitle = preNameTitle; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Instant getBirthDate() { return birthDate; }
    public void setBirthDate(Instant birthDate) { this.birthDate = birthDate; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public Map<String, Object> getOtherContactInfo() { return otherContactInfo; }
    public void setOtherContactInfo(Map<String, Object> otherContactInfo) { this.otherContactInfo = otherContactInfo; }

    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) {
        this.notes = notes == null ? new ArrayList<>() : new ArrayList<>(notes);
    }

}
