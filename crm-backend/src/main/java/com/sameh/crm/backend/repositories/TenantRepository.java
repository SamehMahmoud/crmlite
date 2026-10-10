package com.sameh.crm.backend.repositories;

import com.sameh.crm.backend.entities.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TenantRepository extends JpaRepository<Organization, String> {
}
