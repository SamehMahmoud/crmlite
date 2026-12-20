package com.crmlite.api.notification.controllers;

import java.io.IOException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.notification.services.EmitterRegistery;
import com.crmlite.api.organization.entities.UserOrg;
import com.crmlite.api.organization.entities.UserOrg.UserRole;
import com.crmlite.api.organization.security.OrganizationAuthorization;
import com.crmlite.common.Constant;

@RestController
@RequestMapping(Constant.NOTIFICATION_PATH + "/{org_id}")
public class Sse {


    private final OrganizationAuthorization authorization;
    private final EmitterRegistery registery;
    

    public Sse(OrganizationAuthorization authorization, EmitterRegistery registery){
        this.authorization = authorization;
        this.registery = registery;
    }

    @GetMapping("/subscribe")
    public SseEmitter startStream(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable("org_id") String orgId
    ){

        String userId = userDetails.getId();

        UserOrg.UserRole role = this.authorization.getUserRole(orgId, userId).orElseThrow(()-> new IllegalAccessError("Invalid access"));
        
        SseEmitter emitter = this.registery.initEmitter(orgId, userId, role);

        try {
            emitter.send("subscribed");
            System.out.println("User '" + userDetails.getUsername() + " has initialized a new SseEmitter");
        } catch (IOException e) {
            e.printStackTrace();
        }

        return emitter;

    }

    


}
