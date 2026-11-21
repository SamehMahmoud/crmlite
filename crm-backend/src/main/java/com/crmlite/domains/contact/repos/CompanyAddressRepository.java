package com.crmlite.domains.contact.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.domains.contact.entities.CompanyAddress;
import com.crmlite.domains.contact.entities.CompanyAddressId;

@Repository
public interface CompanyAddressRepository extends JpaRepository<CompanyAddress, CompanyAddressId> {
}
