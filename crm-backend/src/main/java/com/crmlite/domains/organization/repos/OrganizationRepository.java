package com.crmlite.domains.organization.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.domains.organization.entities.Organization;

@Repository 
public interface OrganizationRepository extends JpaRepository<Organization,String> {



}
