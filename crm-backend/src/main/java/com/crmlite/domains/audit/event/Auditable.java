package com.crmlite.domains.audit.event;

import com.crmlite.domains.audit.entities.AuditLog;

public interface Auditable {

    public AuditLog toAuditLog();

}
