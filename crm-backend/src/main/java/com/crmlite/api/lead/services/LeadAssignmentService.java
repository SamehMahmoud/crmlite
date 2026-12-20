package com.crmlite.api.lead.services;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.events.LeadAssignmentEvent;
import com.crmlite.api.lead.repos.LeadRepository;

@Service
public class LeadAssignmentService {

    private final LeadRepository leadRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    public LeadAssignmentService(LeadRepository repository){
        this.leadRepository = repository;
    }

    @Transactional
    public String assignLead(Lead lead){


        String assigneeUserId = this.leadRepository.assignLeadRoundRobin(lead.getOrgId(), lead.getId());

        if(assigneeUserId == null){
            throw new IllegalStateException("No eligible members available for Lead assignment. LeadId="
            + lead.getId() + ", orgId=" + lead.getOrgId());
        }

        lead.setAssigneeUserId(assigneeUserId);
        
        this.eventPublisher.publishEvent(new LeadAssignmentEvent(lead, Instant.now()));

        return assigneeUserId;
    }


}
