package com.sameh.crm.backend.domains.organization.events;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class MembershipInvitationListener {

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT )
    protected void publishMemebershipInvitation(MembershipInvitationEvent invitationEvent){
        
    }

}
