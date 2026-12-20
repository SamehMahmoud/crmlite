package com.crmlite.api.organization.events;

import java.time.Instant;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.crmlite.api.notification.entities.Notification;
import com.crmlite.api.notification.services.NotificationService;
import com.crmlite.api.organization.entities.MembershipInvitation;
import com.crmlite.api.organization.entities.MembershipInvitation.InvitationStatus;

@Component
public class MembershipInvitationListener {


    private NotificationService notificationService;

    public MembershipInvitationListener(NotificationService notificationService){
        this.notificationService = notificationService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT )
    protected void publishMemebershipInvitation(MembershipInvitationEvent invitationEvent){
        
        String invitee = invitationEvent.getInvitation().getInviteeEmail();

        MembershipInvitation invitation = invitationEvent.getInvitation();

        InvitationStatus status = invitation.getStatus();

        if(status == InvitationStatus.ACCEPTED || status == InvitationStatus.REJECTED){

            StringBuilder messageBuilder = new StringBuilder(invitee + " has ");

            messageBuilder.append(status.name().toLowerCase() + " your membership invitation");

            String title = "Membership invitation";

            Notification notification = new Notification();
            notification.setBody(messageBuilder.toString());
            notification.setTitle(title);
            notification.setOrgId(invitation.getOrgId());
            notification.setCreatedAt(Instant.now());

            this.notificationService.createNotification(notification, List.of(invitation.getCreatedBy()));

        }

    }

}
