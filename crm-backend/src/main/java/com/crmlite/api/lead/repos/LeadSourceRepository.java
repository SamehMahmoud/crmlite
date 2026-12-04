package com.crmlite.api.lead.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import com.crmlite.api.lead.entities.LeadSource;

public interface LeadSourceRepository extends JpaRepository<LeadSource, String> {
}
