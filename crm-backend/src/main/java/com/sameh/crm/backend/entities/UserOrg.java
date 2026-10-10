package com.sameh.crm.backend.entities;

import jakarta.persistence.*;

@Entity
@Table(name="USER_ORG")
public class UserOrg {

    public UserOrg() {
    }

    public UserOrg(User user, Organization org, String role) {
        this.user = user;
        this.organization = org;
        this.role = role;
        this.id = new UserOrgCompositeId();
        this.id.setOrgId(this.organization.getId());
        this.id.setUserId(this.user.getId());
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

    @Column(name="role", nullable = false)
    private String role;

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }


}
