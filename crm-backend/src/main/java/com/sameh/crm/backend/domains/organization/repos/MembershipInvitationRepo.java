package com.sameh.crm.backend.domains.organization.repos;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

@Repository 
public interface MembershipInvitationRepo extends JpaRepository<MembershipInvitation, String> {


    //public Collection<MembershipInvitation> findByUserId(String userId, Pageable pageable);


    @Query("SELECT m from MembershipInvitation m WHERE m.inviteeUserId = :inviteeUserId AND m.revokedAt IS NULL AND m.expiresAt > CURRENT_TIMESTAMP AND acceptedAt IS NULL")
    public List<MembershipInvitation> findUserActiveInvitations(@Param("inviteeUserId") String inviteeUserId, Pageable pageable);


    public List<MembershipInvitation> findByOrgId(String orgId, Pageable pageable);

    public Optional<MembershipInvitation> findByIdAndInviteeUserId(String id, String inviteeUserId);

    @Query("""
            SELECT i
            FROM MembershipInvitation i
            WHERE i.id = :id
            AND i.inviteeUserId = :inviteeUserId
            AND i.revokedAt IS NULL
            AND i.expiresAt > CURRENT_TIMESTAMP
            """)
    public Optional<MembershipInvitation> findActiveInviteeInvitation(@Param("id") String id, @Param("inviteeUserId") String inviteeUserId);

    @Modifying
    @Query("""
            UPDATE MembershipInvitation i SET i.acceptedAt = :acceptanceTime
            WHERE i.id = :id AND i.inviteeUserId = :inviteeUserId
            AND i.expiresAt > CURRENT_TIMESTAMP AND i.revokedAt IS NULL
            AND i.acceptedAt IS NULL
            """)
    public int acceptInvitationByInvitee(@Param("id") String id, @Param("inviteeUserId") String inviteeUserId, @Param("acceptanceTime") Instant acceptanceTime);
    

    @Query("""
            SELECT COUNT(i.id) FROM MembershipInvitation i 
            WHERE i.inviteeEmail = :inviteeEmail 
            AND i.orgId = :orgId AND i.expiresAt > CURRENT_TIMESTAMP AND i.revokedAt IS NULL AND i.acceptedAt IS NULL
        """)
    public int getValidInvitationsCount(@Param("inviteeEmail")String email, @Param("orgId") String organizationId);

}
