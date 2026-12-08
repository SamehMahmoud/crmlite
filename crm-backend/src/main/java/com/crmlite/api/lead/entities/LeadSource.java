package com.crmlite.api.lead.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "LEAD_SOURCE")
public class LeadSource {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name="org_id", nullable = false, length = 36)
    private String orgId;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name="created_at", nullable = false)
    private Instant createdAt;

    public LeadSource() {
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onPrePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        if(createdAt == null)
            this.createdAt = Instant.now();
    }
}
