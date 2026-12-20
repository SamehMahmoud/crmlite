package com.crmlite.api.lead.events;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.services.LeadAssignmentService;
import com.crmlite.common.CRUD;

public class LeadAssigner {


    private LeadAssignmentService leadAssignmentService;

    public LeadAssigner(LeadAssignmentService service){
        this.leadAssignmentService = service;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLeadCreation(LeadEvent event){

        if(event.getOperation() == CRUD.CREATE){
            
            Lead lead = event.getLead();

            String userId = this.leadAssignmentService.assignLead(lead);


        }
        
        



    }

}
