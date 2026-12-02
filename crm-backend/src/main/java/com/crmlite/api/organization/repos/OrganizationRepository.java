package com.crmlite.api.organization.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crmlite.api.organization.entities.Organization;

@Repository 
public interface OrganizationRepository extends JpaRepository<Organization,String> {



}
