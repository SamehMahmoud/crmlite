package com.crmlite.domains.contact.entities;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class CompanyAddressId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "company_id", nullable = false, length = 36)
    private String companyId;

    @Column(name = "address_id", nullable = false, length = 36)
    private String addressId;

    public CompanyAddressId() {
    }

    public CompanyAddressId(String companyId, String addressId) {
        this.companyId = companyId;
        this.addressId = addressId;
    }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public String getAddressId() { return addressId; }
    public void setAddressId(String addressId) { this.addressId = addressId; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        CompanyAddressId that = (CompanyAddressId) other;
        return Objects.equals(companyId, that.companyId)
                && Objects.equals(addressId, that.addressId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(companyId, addressId);
    }
}
