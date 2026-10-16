package com.sameh.crm.backend.domains.organization.dto;

public record InvitationAcceptanceResponse(String invitationId, String organizationId, String role, String status) {

}
