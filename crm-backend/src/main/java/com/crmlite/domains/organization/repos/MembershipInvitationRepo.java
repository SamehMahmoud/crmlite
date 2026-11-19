package com.crmlite.domains.organization.repos;


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.crmlite.domains.organization.dto.OrgMembershipInvitationDTO;
import com.crmlite.domains.organization.dto.UserMembershipInvitationDTO;
import com.crmlite.domains.organization.entities.MembershipInvitation;

@Repository 
public interface MembershipInvitationRepo extends JpaRepository<MembershipInvitation, String> {


        @Query("""
                SELECT new com.crmlite.domains.organization.dto.UserMembershipInvitationDTO(
                m.id,
                m.intendedRole,
                m.createdAt,
                m.expiresAt,
                u.id,
                u.username,
                o.id,
                o.name
                ) 
                FROM MembershipInvitation m
                JOIN User u ON u.id = m.createdBy
                JOIN Organization o ON o.id = m.orgId
                WHERE 
                (m.inviteeUserId = :inviteeUserId
                OR
                m.inviteeEmail = :inviteeEmail)
                AND m.expiresAt > CURRENT_TIMESTAMP 
                AND m.status = 'PENDING'
        """)
        public List<UserMembershipInvitationDTO> findUserActiveInvitations(@Param("inviteeUserId") String inviteeUserId, @Param ("inviteeEmail") String email, Pageable pageable);


        @Query("""
                SELECT new com.crmlite.domains.organization.dto.OrgMembershipInvitationDTO(
                        m.id,
                        m.inviteeEmail,
                        iu.id,
                        iu.username,
                        m.intendedRole,
                        u.id,
                        u.username,                        
                        m.createdAt,
                        m.expiresAt,
                        m.status
                ) 
                FROM MembershipInvitation m
                JOIN User u ON u.id = m.createdBy
                JOIN Organization o ON o.id = m.orgId
                LEFT JOIN User iu ON iu.id = m.inviteeUserId
                WHERE 
                m.orgId = :orgId
        """)
    public List<OrgMembershipInvitationDTO> findByOrgId(@Param("orgId")String orgId, Pageable pageable);

    public Optional<MembershipInvitation> findByIdAndInviteeUserId(String id, String inviteeUserId);

    @Query("""
            SELECT i
            FROM MembershipInvitation i
            WHERE
                i.id = :invitationId
                AND i.inviteeEmail = :inviteeEmail
                AND i.expiresAt > CURRENT_TIMESTAMP
                AND status = 'PENDING'
            """)
    public Optional<MembershipInvitation> findActiveInviteeInvitation(
                @Param("invitationId") String invitationId,
                @Param("inviteeEmail")String inviteeEmail);

    @Query("""
            SELECT i
            FROM MembershipInvitation i
            WHERE i.id = :invitationId
                AND i.orgId = :orgId
                AND i.expiresAt > CURRENT_TIMESTAMP
                AND i.status = 'PENDING'
            """)
    public Optional<MembershipInvitation> findActiveOrganizationInvitation(
                @Param("invitationId") String invitationId,
                @Param("orgId") String orgId);

    @Modifying
    @Query("""
            UPDATE MembershipInvitation i 
                SET i.status = 'ACCEPTED'
            WHERE 
                i.id = :id 
                AND i.inviteeEmail = :inviteeEmail
                AND i.expiresAt > CURRENT_TIMESTAMP 
                AND i.status = 'PENDING'
            """)
    public int acceptInvitationByInvitee(
                @Param("id") String id, 
                @Param("inviteeEmail") String inviteeUserId
        );

    @Modifying
    @Query("""
            UPDATE MembershipInvitation i 
                SET i.status = 'REJECTED'
            WHERE 
                i.id = :id 
                AND i.inviteeEmail = :inviteeEmail
                AND i.expiresAt > CURRENT_TIMESTAMP 
                AND i.status = 'PENDING'
            """)
    public int rejectInvitationByInvitee(
                @Param("id") String id, 
                @Param("inviteeEmail") String inviteeUserId
        );        

    @Modifying
    @Query("""
            UPDATE MembershipInvitation i
                SET i.status = 'REVOKED'
            WHERE i.id = :id
                AND i.orgId = :orgId
                AND i.expiresAt > CURRENT_TIMESTAMP
                AND i.status = 'PENDING'
            """)
    public int revokeInvitationByOrganization(
                @Param("id") String id,
                @Param("orgId") String orgId);
    

    @Query("""
            SELECT COUNT(i.id) 
            FROM MembershipInvitation i 
            WHERE 
                i.inviteeEmail = :inviteeEmail 
                AND i.orgId = :orgId 
                AND i.expiresAt > CURRENT_TIMESTAMP
                AND i.status = 'PENDING'
        """)
    public int getValidInvitationsCount(@Param("inviteeEmail")String email, @Param("orgId") String organizationId);

}
