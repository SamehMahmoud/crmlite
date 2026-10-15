package com.sameh.crm.backend.domains.organization.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MembershipInvitationRequest {

    private String inviteeEmail;
    private String intendedRole;
    

}
