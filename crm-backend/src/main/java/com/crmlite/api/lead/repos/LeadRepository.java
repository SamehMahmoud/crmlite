package com.crmlite.api.lead.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import com.crmlite.api.lead.dto.LeadDTO;
import com.crmlite.api.lead.dto.LeadPreviewDTO;
import com.crmlite.api.lead.dto.LeadStatusSummary;
import com.crmlite.api.lead.entities.Lead;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeadRepository extends JpaRepository<Lead, String> {

    @Query("""
        SELECT new com.crmlite.api.lead.dto.LeadPreviewDTO(
            lead.id,
            lead.name,
            lead.email,
            lead.phone,
            lead.jobTitle,
            lead.companyName,
            lead.website,
            lead.status,
            leadSource.name,
            leadSource.type,
            lead.createdAt
        )
        FROM Lead lead
        LEFT JOIN lead.leadSource leadSource
        WHERE lead.orgId = :organizationId
    """)
    Page<LeadPreviewDTO> findLeadPreviewsByOrgId(@Param("organizationId") String organizationId, Pageable pageable);

    @Query("""
        SELECT new com.crmlite.api.lead.dto.LeadPreviewDTO(
            lead.id,
            lead.name,
            lead.email,
            lead.phone,
            lead.jobTitle,
            lead.companyName,
            lead.website,
            lead.status,
            leadSource.name,
            leadSource.type,
            lead.createdAt
        )
        FROM Lead lead
        LEFT JOIN lead.leadSource leadSource
        WHERE lead.orgId = :organizationId AND lead.assigneeUserId = :userId
    """)
    Page<LeadPreviewDTO> findAssignedLeadPreviewsByOrgId(
            @Param("organizationId") String organizationId,
            @Param("userId") String userId,
            Pageable pageable);

    @Query("""
        SELECT new com.crmlite.api.lead.dto.LeadDTO(
            lead.id,
            lead.name,
            lead.status,
            lead.jobTitle,
            lead.companyName,
            lead.phone,
            lead.email,
            lead.website,
            lead.createdBy,
            lead.createdAt,
            leadSource.id,
            leadSource.name,
            leadSource.type,
            lead.budget,
            lead.extraFields,
            lead.assigneeUserId,
            creator.username,
            assignee.username
        )
        FROM Lead lead
        LEFT JOIN lead.leadSource leadSource
        LEFT JOIN User creator ON creator.id = lead.createdBy
        LEFT JOIN User assignee ON assignee.id = lead.assigneeUserId
        WHERE lead.id = :leadId AND lead.orgId = :organizationId
    """)
    Optional<LeadDTO> findLeadDTOByIdAndOrgId(
            @Param("leadId") String leadId,
            @Param("organizationId") String organizationId);

    Optional<Lead> findByIdAndOrgId(String leadId, String organizationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT lead FROM Lead lead WHERE lead.id = :leadId AND lead.orgId = :organizationId")
    Optional<Lead> findByIdAndOrgIdForUpdate(
            @Param("leadId") String leadId,
            @Param("organizationId") String organizationId);

    @Modifying
    @Query("delete from Lead lead where lead.id = :leadId and lead.orgId = :organizationId")
    int deleteByLeadIdAndOrganizationId(@Param("leadId") String leadId,
                                        @Param("organizationId") String organizationId);

    @Query("""
        SELECT new com.crmlite.api.lead.dto.LeadStatusSummary(
            l.status,
            COUNT(l)
        )
        FROM Lead l
        WHERE l.orgId = :orgId
        GROUP BY l.status 
    """)
    public List<LeadStatusSummary> getStatusSummaries(@Param("orgId") String orgId);

    @Query("""
        SELECT new com.crmlite.api.lead.dto.LeadStatusSummary(
            l.status,
            COUNT(l)
        )
        FROM Lead l
        WHERE l.orgId = :orgId AND l.assigneeUserId = :assigneeUserId
        GROUP BY l.status
    """)
    List<LeadStatusSummary> getStatusSummariesByOrgIdAndAssigneeUserId(
            @Param("orgId") String orgId,
            @Param("assigneeUserId") String assigneeUserId);



    @Query(value=""" 
            SELECT assign_lead_round_robin(:leadId, :orgId)
        """, 
    nativeQuery=true)
    public String assignLeadRoundRobin(@Param("orgId") String orgId, @Param("leadId") String leadId);



}
