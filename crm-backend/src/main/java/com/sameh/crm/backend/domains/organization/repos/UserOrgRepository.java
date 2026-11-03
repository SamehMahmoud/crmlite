package com.sameh.crm.backend.domains.organization.repos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.domains.organization.dto.OrganizationMember;
import com.sameh.crm.backend.domains.organization.entities.UserOrg;
import com.sameh.crm.backend.domains.organization.entities.UserOrgCompositeId;

@Repository
public interface UserOrgRepository extends JpaRepository<UserOrg, UserOrgCompositeId> {

    List<UserOrg> findAllByUser_Id(String userId);


    @Modifying
    @Query("""
            DELETE FROM UserOrg m WHERE m.organization.id = :orgId AND m.user.id = :userId AND m.role <> :role
            """) 
    public int deleteMembershipIfNotHasRole(
                @Param("orgId") String organizationId, 
                @Param("userId") String memberUserId, 
                @Param("role") UserOrg.UserRole role);


    @Query("""
            SELECT new com.sameh.crm.backend.domains.organization.dto.OrganizationMember(
                u.id, u.username, u.email, u.phone, m.role, m.createdAt
            )
            FROM UserOrg m
            JOIN m.user u
            WHERE m.organization.id = :orgId
            """)
    public List<OrganizationMember> getOrganizationMembers(@Param("orgId") String organizationId, Pageable pageable);



    @Query("""
            SELECT m.role FROM UserOrg m WHERE m.id.userId = :userId AND m.id.orgId = :organizationId
            """)
    public Optional<UserOrg.UserRole> findRole(@Param("organizationId") String organizationId, @Param("userId") String userId);


}
