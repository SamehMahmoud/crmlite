package com.sameh.crm.backend.entities;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name="ORGANIZATION")
public class Organization {

    public enum OrgStatus{
        ACTIVE, INACTIVE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="id")
    private String id;

    @Column(name="name", nullable = false)
    private String name;

    @Column(name="email", nullable = false, unique = true)
    private String email;

    @Column(name="phone")
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable = false)
    private OrgStatus status;

    @Column(name="created_at", nullable = false)
    private Instant createdAt;

    @Column(name="created_by", nullable = false)
    private String createdBy;

    public Organization() {
    }

    public Organization(String name, String email, String phone) {
        this(name,email,phone,OrgStatus.ACTIVE, Instant.now());
    }

    public Organization(String name, String email, String phone, OrgStatus status, Instant instant) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.createdAt= instant;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public OrgStatus getStatus() {
        return status;
    }

    public void setStatus(OrgStatus status) {
        this.status = status;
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

    @Override
    public String toString() {
        return "Organization{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", createBy='" + createdBy + '\'' +
                '}';
    }
}
