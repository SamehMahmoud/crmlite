package com.crmlite.domains.audit.services;

import com.crmlite.domains.audit.event.Auditable;


public interface AuditLogService {

    public void recordEvent(Auditable auditable);
    

}
