package com.sameh.crm.backend.domains.customer.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name="CUSTOMER")
public class Customer {

    public enum CustomerType{
        INDIVIDUAL, ORGANIZATION
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="id", nullable = false)
    private String id;

//    @ManyToOne
//    @JoinColumn(name="tenant_id", nullable = false)
//    private Tenant tenant;

    @Column(name="org_id", nullable = false)
    private String orgId;

    @Enumerated(EnumType.STRING)
    @Column(name="type", nullable = false)
    private CustomerType type;

    @Column(name="name", nullable = false)
    private String name;

//    @ManyToOne
//    @JoinColumn(name="created_by", nullable = false)
//    private User createdBy;

    @Column(name="created_by", nullable = false)
    private String createdBy;

    @Column(name="created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name="customer_id")
    private List<ContactPoint> contactPoints;

    public Customer() {
    }

    public Customer(String orgId, CustomerType type, String name, String userId) {
        this(orgId, type, name, userId, Instant.now());
    }

    public Customer(String orgId, CustomerType type, String name, String userId, Instant createdAt) {
        this.orgId = orgId;
        this.type = type;
        this.name = name;
        this.createdBy = userId;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public CustomerType getType() {
        return type;
    }

    public void setType(CustomerType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<ContactPoint> getContactPoints() {
        return contactPoints;
    }

    public void setContactPoints(List<ContactPoint> contactPoints) {
        this.contactPoints = contactPoints;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String tenantId) {
        this.orgId = tenantId;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id='" + id + '\'' +
                ", orgId=" + orgId +
                ", type=" + type +
                ", name='" + name + '\'' +
                ", createdBy=" + createdBy +
                ", createdAt=" + createdAt +
                ", contactPoints=" + contactPoints +
                '}';
    }
}
