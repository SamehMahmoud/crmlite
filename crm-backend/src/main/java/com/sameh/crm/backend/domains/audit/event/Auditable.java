package com.sameh.crm.backend.domains.audit.event;

import com.sameh.crm.backend.domains.audit.entities.AuditLog;

public interface Auditable {

    public AuditLog toAuditLog();

}
