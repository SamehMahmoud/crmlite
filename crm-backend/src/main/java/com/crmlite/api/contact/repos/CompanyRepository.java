package com.crmlite.api.contact.repos;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.api.contact.entities.Company;

@Repository
public interface CompanyRepository extends JpaRepository<Company, String> {
    Page<Company> findAllByOrgId(String orgId, Pageable pageable);

    Optional<Company> findByIdAndOrgId(String id, String orgId);
}
