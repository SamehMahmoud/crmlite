package com.sameh.crm.backend.domains.lead.repos;

import com.sameh.crm.backend.domains.lead.entities.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadRepository extends JpaRepository<Lead, String> {

    @Modifying
    @Query("delete from Lead lead where lead.id = :leadId and lead.orgId = :organizationId")
    int deleteByLeadIdAndOrganizationId(@Param("leadId") String leadId,
                                        @Param("organizationId") String organizationId);
}
