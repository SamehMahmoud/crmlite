package com.crmlite.api.audit.event;

import com.crmlite.api.audit.entities.AuditLog;

public interface Auditable {

    public AuditLog toAuditLog();

}
