package com.sameh.crm.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.entities.Organization;

@Repository 
public interface OrganizationRepository extends JpaRepository<Organization,String> {



}
