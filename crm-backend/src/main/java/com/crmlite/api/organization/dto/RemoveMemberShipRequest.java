package com.crmlite.api.organization.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RemoveMemberShipRequest {

    private String userId;
    private String organizationId;
    

}
