CREATE TABLE NOTIFICATION(
    id varchar(36) NOT NULL PRIMARY KEY,
    title varchar(100) NOT NULL,
    body varchar(255) NOT NULL,
    org_id varchar(36) NOT NULL,
    created_at timestamptz NOT NULL
);

CREATE INDEX notification_org_created_idx
ON NOTIFICATION(org_id, created_at DESC);

CREATE TABLE NOTIFICATION_TARGET(
    id varchar(36) PRIMARY KEY,
    notification_id varchar(36) NOT NULL REFERENCES NOTIFICATION(id) ON DELETE CASCADE,
    user_id varchar(36) NOT NULL REFERENCES APP_USER(id),
    read_at timestamptz NULL,
    CONSTRAINT notification_user_const UNIQUE (notification_id,user_id)
);

CREATE INDEX user_unread_notifications_idx
ON notification_target(user_id, notification_id);
