package com.sameh.crm.backend.domains.organization.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RemoveMemberShipRequest {

    private String userId;
    private String organizationId;
    

}
