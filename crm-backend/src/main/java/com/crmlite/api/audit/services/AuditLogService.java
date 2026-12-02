package com.crmlite.api.audit.services;

import com.crmlite.api.audit.event.Auditable;


public interface AuditLogService {

    public void recordEvent(Auditable auditable);
    

}
