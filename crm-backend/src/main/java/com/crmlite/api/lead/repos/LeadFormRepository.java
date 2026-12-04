package com.crmlite.api.lead.repos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crmlite.api.lead.dto.LeadFormPreviewDTO;
import com.crmlite.api.lead.entities.LeadForm;

public interface LeadFormRepository extends JpaRepository<LeadForm, String> {

    List<LeadForm> findAllByOrgIdOrderByCreatedAtDesc(String organizationId);

    Optional<LeadForm> findByIdAndOrgId(String formId, String organizationId);


    @Query("""
        SELECT new com.crmlite.api.lead.dto.LeadFormPreviewDTO(
            f.id,
            f.formName,
            f.active,
            f.createdBy,
            u.username,
            f.expiresAt,
            COUNT(l.id)
        )
        FROM LeadForm f
        JOIN User u on u.id = f.createdBy
        LEFT JOIN Lead l on l.leadSource.id = f.id
        WHERE f.orgId = :organizationId
        GROUP BY f.id, u.id
        
    """)
    List<LeadFormPreviewDTO> getSummary(@Param("organizationId") String organizationId);

}
