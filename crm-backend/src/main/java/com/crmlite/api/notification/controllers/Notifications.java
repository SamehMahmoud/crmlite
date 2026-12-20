package com.crmlite.api.notification.controllers;

import java.util.Collection;


import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.notification.dto.NotificationDTO;
import com.crmlite.api.notification.services.NotificationService;
import com.crmlite.common.Constant;

@RestController
@RequestMapping(Constant.API_PATH + "/organizations/{org_id}/notifications")
public class Notifications {


    private final NotificationService service;

    public Notifications(NotificationService service){
        this.service = service;
    }


    @PreAuthorize("@organizationAuthorization.isMember(#p1)")
    @GetMapping
    public ResponseEntity<Collection<NotificationDTO>> getUserNotifications(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable("org_id") String orgId,
        @RequestParam(name = "page", defaultValue = "0") int page,
        @RequestParam(name = "pageSize", defaultValue = "12") int pageSize){


        if (page < 0 || pageSize < 1 || pageSize > 100) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(page, pageSize);

        String userId = userDetails.getId();
        
        Collection<NotificationDTO> notificationDTOs = this.service.getNotificationsForUser(orgId, 
            userId, pageable);

        return ResponseEntity.ok(notificationDTOs);

    }

    @PreAuthorize("@organizationAuthorization.isMember(#p2)")
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Void> markNotificationAsRead(
        @AuthenticationPrincipal CrmUserDetails userDetails,
        @PathVariable("notificationId") String notificationId,
        @PathVariable("org_id") String orgId
    ) {
        this.service.markAsRead(notificationId, userDetails.getId());
        return ResponseEntity.noContent().build();
    }

}
