CREATE TABLE LEAD_STATUS_HISTORY (
    id varchar(36) PRIMARY KEY,
    lead_id varchar(36) NOT NULL REFERENCES LEAD(id) ON DELETE CASCADE,
    old_status varchar(50),
    new_status varchar(50) NOT NULL,
    changed_by varchar(36) REFERENCES APP_USER(id),
    changed_at timestamptz NOT NULL
);

CREATE INDEX lead_status_history_lead_changed_at_idx
    ON LEAD_STATUS_HISTORY (lead_id, changed_at DESC);
