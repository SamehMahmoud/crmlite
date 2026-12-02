package com.crmlite.api.contact.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.api.contact.entities.CompanyAddress;
import com.crmlite.api.contact.entities.CompanyAddressId;

@Repository
public interface CompanyAddressRepository extends JpaRepository<CompanyAddress, CompanyAddressId> {
}
