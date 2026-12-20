package com.crmlite.api.lead.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crmlite.api.lead.dto.LeadStatusHistoryDTO;
import com.crmlite.api.lead.entities.LeadStatusHistory;

public interface LeadStatusHistoryRepository extends JpaRepository<LeadStatusHistory, String> {

    @Query("""
            SELECT new com.crmlite.api.lead.dto.LeadStatusHistoryDTO(
                history.id,
                history.lead.id,
                history.oldStatus,
                history.newStatus,
                actor.username,
                history.changedAt
            )
            FROM LeadStatusHistory history
            LEFT JOIN User actor ON actor.id = history.changedBy
            WHERE history.lead.id = :leadId AND history.lead.orgId = :organizationId
            """)
    Page<LeadStatusHistoryDTO> findLeadStatusHistories(
            @Param("leadId") String leadId,
            @Param("organizationId") String organizationId,
            Pageable pageable);
}
