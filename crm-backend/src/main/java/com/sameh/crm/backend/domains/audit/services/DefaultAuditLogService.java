package com.sameh.crm.backend.domains.audit.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.sameh.crm.backend.domains.audit.event.Auditable;

@Service
public class DefaultAuditLogService implements AuditLogService {

    private AuditLogWriter writer;

    private static final Logger LOG = LoggerFactory.getLogger(AuditLogService.class);

    public DefaultAuditLogService(AuditLogWriter writer) {
        this.writer = writer;
    }

    public void recordEvent(Auditable auditable){
        try{
            this.writer.writeEvent(auditable);
        }catch(Throwable thrw){
            LOG.error("Error occurred writing the Auditable object", thrw);
        }
    }

}
