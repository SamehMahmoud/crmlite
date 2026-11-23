package com.crmlite.domains.lead.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.crmlite.domains.lead.dto.LeadStatusSummary;
import com.crmlite.domains.lead.entities.Lead;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadRepository extends JpaRepository<Lead, String> {

    Page<Lead> findAllByOrgId(String organizationId, Pageable pageable);

    Optional<Lead> findByIdAndOrgId(String leadId, String organizationId);

    @Modifying
    @Query("delete from Lead lead where lead.id = :leadId and lead.orgId = :organizationId")
    int deleteByLeadIdAndOrganizationId(@Param("leadId") String leadId,
                                        @Param("organizationId") String organizationId);

    @Query("""
        SELECT new com.crmlite.domains.lead.dto.LeadStatusSummary(
            l.status,
            COUNT(l)
        )
        FROM Lead l
        WHERE l.orgId = :orgId
        GROUP BY l.status 
    """)
    public List<LeadStatusSummary> getStatusSummaries(@Param("orgId") String orgId);
}
