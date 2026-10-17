package com.sameh.crm.backend.domains.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MembershipInvitationRequest {

    public static enum InviteeRefernceType{
        USER_ID, EMAIL
    }

    @NotBlank(message = "invitee refrence can't be empty")
    private String inviteeReference;

    @NotNull(message = "invitee refrence type can't be empty")
    private InviteeRefernceType inviteeReferenceType;

    @NotBlank(message = "intended role can't be empty")
    private String intendedRole;
    

}
