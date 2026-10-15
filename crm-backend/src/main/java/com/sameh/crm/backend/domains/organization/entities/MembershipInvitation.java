package com.sameh.crm.backend.domains.organization.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

import com.sameh.crm.backend.domains.organization.entities.UserOrg.UserRole;

@Entity
@Table(name = "MEMBERSHIP_INVITATION")
public class MembershipInvitation {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "invitee_email", nullable = false, length = 50)
    private String inviteeEmail;

    @Column(name = "invitee_user_id", length = 36)
    private String inviteeUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "intended_role", nullable = false, length = 50)
    private UserOrg.UserRole intendedRole;

    @Column(name = "org_id", nullable = false, length = 36)
    private String orgId;

    @Column(name = "created_by", nullable = false, length = 36)
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "invitation_hash", nullable = false, unique = true)
    private String invitationHash;

    public MembershipInvitation() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInviteeEmail() {
        return inviteeEmail;
    }

    public void setInviteeEmail(String inviteeEmail) {
        this.inviteeEmail = inviteeEmail;
    }

    public String getInviteeUserId() {
        return inviteeUserId;
    }

    public void setInviteeUserId(String inviteeUserId) {
        this.inviteeUserId = inviteeUserId;
    }

    public UserOrg.UserRole getIntendedRole() {
        return intendedRole;
    }

    public void setIntendedRole(UserOrg.UserRole intendedRole) {
        this.intendedRole = intendedRole;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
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

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(Instant acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    public String getInvitationHash() {
        return invitationHash;
    }

    public void setInvitationHash(String invitationHash) {
        this.invitationHash = invitationHash;
    }

    @Override
    public String toString() {
        return "MembershipInvitation [id=" + id + ", inviteeEmail=" + inviteeEmail + ", inviteeUserId=" + inviteeUserId
                + ", intendedRole=" + intendedRole + ", orgId=" + orgId + ", createdBy=" + createdBy + ", createdAt="
                + createdAt + ", expiresAt=" + expiresAt + ", acceptedAt=" + acceptedAt + ", revokedAt=" + revokedAt
                + ", invitationHash=" + invitationHash + "]";
    }

    
}
