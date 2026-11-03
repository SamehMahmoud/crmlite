package com.sameh.crm.backend.domains.audit.services;

import com.sameh.crm.backend.domains.audit.event.Auditable;


public interface AuditLogService {

    public void recordEvent(Auditable auditable);
    

}
