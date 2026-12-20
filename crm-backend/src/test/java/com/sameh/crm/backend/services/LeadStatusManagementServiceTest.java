package com.sameh.crm.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.crmlite.api.auth.services.CrmUserDetails;
import com.crmlite.api.lead.dto.LeadStatusHistoryDTO;
import com.crmlite.api.lead.dto.LeadPreviewDTO;
import com.crmlite.api.lead.dto.LeadRequest;
import com.crmlite.api.lead.entities.Lead;
import com.crmlite.api.lead.entities.LeadStatus;
import com.crmlite.api.lead.entities.LeadStatusHistory;
import com.crmlite.api.lead.entities.LeadSource;
import com.crmlite.api.lead.events.LeadStatusChangedEvent;
import com.crmlite.api.lead.repos.LeadRepository;
import com.crmlite.api.lead.repos.LeadSourceRepository;
import com.crmlite.api.lead.repos.LeadStatusHistoryRepository;
import com.crmlite.api.lead.services.LeadService;
import com.crmlite.api.organization.entities.UserOrg.UserRole;
import com.crmlite.api.organization.repos.UserOrgRepository;

@ExtendWith(MockitoExtension.class)
class LeadStatusManagementServiceTest {

    private static final String ORGANIZATION_ID = "organization-1";
    private static final String LEAD_ID = "lead-1";
    private static final String USER_ID = "user-1";

    @Mock
    private LeadRepository leadRepository;
    @Mock
    private LeadSourceRepository leadSourceRepository;
    @Mock
    private LeadStatusHistoryRepository historyRepository;
    @Mock
    private UserOrgRepository userOrgRepository;
    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    private LeadService service;
    private CrmUserDetails actor;

    @BeforeEach
    void setUp() {
        service = new LeadService(
                leadRepository, leadSourceRepository, historyRepository, userOrgRepository, eventPublisher);
        actor = new CrmUserDetails(USER_ID, "member", "password", true, "", "");
    }

    @Test
    void allowsEveryDifferentNonConvertedTargetStatus() {
        int acceptedTransitions = 0;
        for (LeadStatus oldStatus : LeadStatus.values()) {
            for (LeadStatus newStatus : LeadStatus.values()) {
                if (oldStatus == newStatus || newStatus == LeadStatus.CONVERTED) {
                    continue;
                }

                reset(leadRepository, historyRepository, userOrgRepository, eventPublisher);
                Lead lead = lead(oldStatus, USER_ID);
                stubStatusChange(lead, UserRole.MEMBER);
                stubPersistence();

                service.changeStatus(LEAD_ID, ORGANIZATION_ID, newStatus, actor);

                assertEquals(newStatus, lead.getStatus());
                verify(historyRepository).save(any(LeadStatusHistory.class));
                verify(eventPublisher).publishEvent(any(LeadStatusChangedEvent.class));
                acceptedTransitions++;
            }
        }
        assertEquals(16, acceptedTransitions);
    }

    @Test
    void reopensDisqualifiedLeadAndWritesStatusHistory() {
        Lead lead = lead(LeadStatus.DISQUALIFIED, USER_ID);
        stubStatusChange(lead, UserRole.MEMBER);
        stubPersistence();

        LeadStatusHistoryDTOAssertions.assertChange(
                service.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.CONTACTED, actor),
                lead, LeadStatus.DISQUALIFIED, LeadStatus.CONTACTED, "member");

        ArgumentCaptor<LeadStatusChangedEvent> eventCaptor = ArgumentCaptor.forClass(LeadStatusChangedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(LeadStatus.DISQUALIFIED, eventCaptor.getValue().oldStatus());
        assertEquals(LeadStatus.CONTACTED, eventCaptor.getValue().newStatus());
        assertEquals("STATUS_CHANGE", eventCaptor.getValue().toAuditLog().getAction());
        assertEquals(USER_ID, eventCaptor.getValue().toAuditLog().getActorUserId());
    }

    @Test
    void firstRecordedChangeAllowsNullOldStatus() {
        Lead lead = lead(null, USER_ID);
        stubStatusChange(lead, UserRole.MEMBER);
        stubPersistence();

        var result = service.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.NEW, actor);

        assertNull(result.oldStatus());
        assertEquals(LeadStatus.NEW, result.newStatus());
    }

    @Test
    void newLeadGetsAnInitialHistoryEntryWithoutChangingItsStatus() {
        LeadSource source = new LeadSource();
        source.setId("source-1");
        Instant createdAt = Instant.parse("2026-01-02T03:04:05Z");
        when(leadSourceRepository.findByIdAndOrgId("source-1", ORGANIZATION_ID))
                .thenReturn(Optional.of(source));
        when(leadRepository.save(any(Lead.class))).thenAnswer(invocation -> {
            Lead lead = invocation.getArgument(0);
            lead.setId(LEAD_ID);
            lead.setStatus(LeadStatus.NEW);
            lead.setCreatedAt(createdAt);
            return lead;
        });
        when(historyRepository.save(any(LeadStatusHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.createBySourceId(new LeadRequest(), ORGANIZATION_ID, "source-1");

        ArgumentCaptor<LeadStatusHistory> historyCaptor = ArgumentCaptor.forClass(LeadStatusHistory.class);
        verify(historyRepository).save(historyCaptor.capture());
        assertNull(historyCaptor.getValue().getOldStatus());
        assertEquals(LeadStatus.NEW, historyCaptor.getValue().getNewStatus());
        assertNull(historyCaptor.getValue().getChangedBy());
        assertEquals(createdAt, historyCaptor.getValue().getChangedAt());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void rejectsRedundantStatusWithoutHistoryOrEvent() {
        Lead lead = lead(LeadStatus.CONTACTED, USER_ID);
        stubStatusChange(lead, UserRole.MEMBER);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.CONTACTED, actor));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(historyRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void rejectsDirectConversionWithoutHistoryOrEvent() {
        Lead lead = lead(LeadStatus.QUALIFIED, USER_ID);
        stubStatusChange(lead, UserRole.MEMBER);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.CONVERTED, actor));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(historyRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void rejectsLeadFromAnotherOrganization() {
        when(userOrgRepository.findRole(ORGANIZATION_ID, USER_ID)).thenReturn(Optional.of(UserRole.MEMBER));
        when(leadRepository.findByIdAndOrgIdForUpdate(LEAD_ID, ORGANIZATION_ID)).thenReturn(Optional.empty());

        assertThrows(jakarta.persistence.EntityNotFoundException.class,
                () -> service.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.CONTACTED, actor));
        verify(historyRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void memberCannotChangeUnassignedOrAnotherMembersLead() {
        Lead lead = lead(LeadStatus.NEW, "another-user");
        stubStatusChange(lead, UserRole.MEMBER);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.CONTACTED, actor));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(historyRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void ownerAndAdminCanChangeAnyLeadInTheirOrganization() {
        for (UserRole role : List.of(UserRole.OWNER, UserRole.ADMIN)) {
            reset(leadRepository, historyRepository, userOrgRepository, eventPublisher);
            Lead lead = lead(LeadStatus.NEW, "another-user");
            stubStatusChange(lead, role);
            stubPersistence();

            service.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.QUALIFIED, actor);

            assertEquals(LeadStatus.QUALIFIED, lead.getStatus());
            verify(historyRepository).save(any(LeadStatusHistory.class));
        }
    }

    @Test
    void memberListIsAlwaysLimitedToAssignedLeads() {
        Pageable pageable = PageRequest.of(0, 12);
        when(userOrgRepository.findRole(ORGANIZATION_ID, USER_ID)).thenReturn(Optional.of(UserRole.MEMBER));
        when(leadRepository.findAssignedLeadPreviewsByOrgId(ORGANIZATION_ID, USER_ID, pageable))
                .thenReturn(new PageImpl<LeadPreviewDTO>(List.of(), pageable, 0));

        service.getLeads(ORGANIZATION_ID, pageable, false, actor);

        verify(leadRepository).findAssignedLeadPreviewsByOrgId(ORGANIZATION_ID, USER_ID, pageable);
        verify(leadRepository, never()).findLeadPreviewsByOrgId(eq(ORGANIZATION_ID), any(Pageable.class));
    }

    @Test
    void ownerAndAdminCanListAnyLead() {
        Pageable pageable = PageRequest.of(0, 12);
        for (UserRole role : List.of(UserRole.OWNER, UserRole.ADMIN)) {
            reset(leadRepository, userOrgRepository);
            when(userOrgRepository.findRole(ORGANIZATION_ID, USER_ID)).thenReturn(Optional.of(role));
            when(leadRepository.findLeadPreviewsByOrgId(ORGANIZATION_ID, pageable))
                    .thenReturn(new PageImpl<LeadPreviewDTO>(List.of(), pageable, 0));

            service.getLeads(ORGANIZATION_ID, pageable, false, actor);

            verify(leadRepository).findLeadPreviewsByOrgId(ORGANIZATION_ID, pageable);
            verify(leadRepository, never()).findAssignedLeadPreviewsByOrgId(
                    eq(ORGANIZATION_ID), eq(USER_ID), any(Pageable.class));
        }
    }

    @Test
    void historyUsesDescendingOrderAndRequestedPage() {
        Lead lead = lead(LeadStatus.CONTACTED, USER_ID);
        when(userOrgRepository.findRole(ORGANIZATION_ID, USER_ID)).thenReturn(Optional.of(UserRole.MEMBER));
        when(leadRepository.findByIdAndOrgId(LEAD_ID, ORGANIZATION_ID)).thenReturn(Optional.of(lead));
        LeadStatusHistoryDTO history = new LeadStatusHistoryDTO(
                "history-1", LEAD_ID, LeadStatus.NEW, LeadStatus.CONTACTED, "member",
                Instant.parse("2026-01-02T03:04:05Z"));
        when(historyRepository.findLeadStatusHistories(eq(LEAD_ID), eq(ORGANIZATION_ID), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(history)));

        var result = service.getStatusHistory(LEAD_ID, ORGANIZATION_ID, 2, 5, actor);

        assertEquals(1, result.getTotalElements());
        assertEquals(LeadStatus.NEW, result.getContent().get(0).oldStatus());
        assertEquals("member", result.getContent().get(0).changedBy());
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(historyRepository).findLeadStatusHistories(eq(LEAD_ID), eq(ORGANIZATION_ID),
                pageableCaptor.capture());
        assertEquals(2, pageableCaptor.getValue().getPageNumber());
        assertEquals(5, pageableCaptor.getValue().getPageSize());
        assertEquals(Sort.Direction.DESC, pageableCaptor.getValue().getSort().getOrderFor("changedAt").getDirection());
        assertEquals(Sort.Direction.DESC, pageableCaptor.getValue().getSort().getOrderFor("id").getDirection());
    }

    @Test
    void rollsBackTransactionWhenHistoryInsertFails() {
        Lead lead = lead(LeadStatus.NEW, USER_ID);
        when(userOrgRepository.findRole(ORGANIZATION_ID, USER_ID)).thenReturn(Optional.of(UserRole.MEMBER));
        when(leadRepository.findByIdAndOrgIdForUpdate(LEAD_ID, ORGANIZATION_ID)).thenReturn(Optional.of(lead));
        when(leadRepository.save(any(Lead.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(historyRepository.save(any(LeadStatusHistory.class)))
                .thenThrow(new IllegalStateException("history insert failed"));

        RecordingTransactionManager transactionManager = new RecordingTransactionManager();
        ProxyFactory proxyFactory = new ProxyFactory(service);
        proxyFactory.addAdvice(new TransactionInterceptor(
                transactionManager, new AnnotationTransactionAttributeSource()));
        LeadService transactionalService = (LeadService) proxyFactory.getProxy();

        assertThrows(IllegalStateException.class,
                () -> transactionalService.changeStatus(LEAD_ID, ORGANIZATION_ID, LeadStatus.CONTACTED, actor));

        assertEquals(1, transactionManager.rollbacks);
        assertEquals(0, transactionManager.commits);
        verify(eventPublisher, never()).publishEvent(any());
    }

    private void stubStatusChange(Lead lead, UserRole role) {
        when(userOrgRepository.findRole(ORGANIZATION_ID, USER_ID)).thenReturn(Optional.of(role));
        when(leadRepository.findByIdAndOrgIdForUpdate(LEAD_ID, ORGANIZATION_ID)).thenReturn(Optional.of(lead));
    }

    private void stubPersistence() {
        when(leadRepository.save(any(Lead.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(historyRepository.save(any(LeadStatusHistory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Lead lead(LeadStatus status, String assigneeUserId) {
        Lead lead = new Lead();
        lead.setId(LEAD_ID);
        lead.setOrgId(ORGANIZATION_ID);
        lead.setStatus(status);
        lead.setAssigneeUserId(assigneeUserId);
        return lead;
    }

    private static class RecordingTransactionManager extends AbstractPlatformTransactionManager {
        private int commits;
        private int rollbacks;

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            commits++;
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            rollbacks++;
        }
    }

    private static final class LeadStatusHistoryDTOAssertions {
        private static void assertChange(
                com.crmlite.api.lead.dto.LeadStatusHistoryDTO result,
                Lead lead,
                LeadStatus oldStatus,
                LeadStatus newStatus,
                String changedBy) {
            assertEquals(lead.getId(), result.leadId());
            assertEquals(oldStatus, result.oldStatus());
            assertEquals(newStatus, result.newStatus());
            assertEquals(changedBy, result.changedBy());
            assertTrue(result.changedAt() != null);
        }
    }
}
