package com.sameh.crm.backend.domains.organization.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sameh.crm.backend.domains.organization.entities.MembershipInvitation;

@Repository 
public interface MembershipInvitationRepo extends JpaRepository<MembershipInvitation, String> {

}
