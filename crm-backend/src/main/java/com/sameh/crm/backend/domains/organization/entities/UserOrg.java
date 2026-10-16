package com.sameh.crm.backend.domains.organization.entities;


import java.time.Instant;

import com.sameh.crm.backend.domains.auth.entities.User;

import jakarta.persistence.*;

@Entity
@Table(name="USER_ORG")
public class UserOrg {

    public enum UserRole {
        OWNER, ADMIN, MEMBER
    }

    public UserOrg() {
    }

    public UserOrg(User user, Organization org, UserRole role, String createdBy, Instant createdAt) {
        this.user = user;
        this.organization = org;
        this.role = role;
        this.createdBy = createdBy;
        this.id = new UserOrgCompositeId();
        this.id.setOrgId(this.organization.getId());
        this.id.setUserId(this.user.getId());
        this.createdAt = createdAt;
    }

    @EmbeddedId
    private UserOrgCompositeId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name="user_id", nullable = false)
    private User user;

    @ManyToOne
    @MapsId("orgId")
    @JoinColumn(name="org_id", nullable = false)
    private Organization organization;

    @Enumerated(EnumType.STRING)
    @Column(name="role", nullable = false, length = 50)
    private UserRole role;

    @Column(name="created_by", nullable = false, length = 36)
    private String createdBy;

    @Column(name="created_at" , nullable = false)
    private Instant createdAt;

    public UserOrgCompositeId getId() {
        return id;
    }

    public void setId(UserOrgCompositeId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization org) {
        this.organization = org;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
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

}
