
CREATE TABLE APP_USER (
    id varchar(36) PRIMARY KEY,
    username varchar(50) UNIQUE NOT NULL,
    password_hash varchar NOT NULL,
    phone varchar(50),
    email varchar(50) UNIQUE NOT NULL,
    first_name varchar(50) NULL,
    last_name varchar(50) NULL,
    status varchar(20) NOT NULL,
    created_at timestamptz NOT NULL
);


CREATE TABLE ORGANIZATION (
    id varchar(36) PRIMARY KEY,
    name varchar(50) NOT NULL,
    phone varchar(50),
    email varchar(50) UNIQUE NOT NULL,
    website varchar(255),
    address varchar(255),
    business_category varchar(100),
    country varchar(60),
    status varchar(20) NOT NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(36) NOT NULL,

    CONSTRAINT chk_organization_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT fk_organization_created_by
        FOREIGN KEY (created_by) REFERENCES APP_USER(id)
);

CREATE INDEX org_created_by_idx ON ORGANIZATION(created_by);
CREATE INDEX org_name_idx ON ORGANIZATION(name);

CREATE TABLE USER_ORG (
    user_id varchar(36) NOT NULL REFERENCES APP_USER(id),
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    role varchar(50) NOT NULL,
    created_by varchar(36) NOT NULL REFERENCES APP_USER(id),
    created_at timestamptz NOT NULL,
    PRIMARY KEY (user_id, org_id)
);

CREATE INDEX user_org_idx ON USER_ORG(org_id);

CREATE TABLE CUSTOMER (
    id varchar(36) PRIMARY KEY,
    name varchar(50) NOT NULL,
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    type varchar(20) NOT NULL,
    created_at timestamptz NOT NULL,
    created_by varchar(36) NOT NULL REFERENCES APP_USER(id)
);

CREATE INDEX customer_org_idx ON CUSTOMER(org_id);
CREATE INDEX customer_user_idx ON CUSTOMER(created_by);

CREATE TABLE CONTACT_POINT (
    id varchar(36) PRIMARY KEY,
    customer_id varchar(36) NOT NULL REFERENCES CUSTOMER(id),
    type varchar NOT NULL,
    contact_value varchar(50) NOT NULL,
    normalized_value varchar(50) NOT NULL,
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    created_at timestamptz NOT NULL,
    created_by varchar(36) NOT NULL REFERENCES APP_USER(id)
);

CREATE UNIQUE INDEX contact_point_org_email_unique_idx
    ON CONTACT_POINT(org_id, normalized_value)
    WHERE type = 'EMAIL';

CREATE INDEX contact_point_customer_idx ON CONTACT_POINT(customer_id);
CREATE INDEX contact_point_nval_idx ON CONTACT_POINT(normalized_value);

CREATE TABLE REFRESH_TOKEN (
    id varchar(36) PRIMARY KEY,
    user_id varchar(36) NOT NULL REFERENCES APP_USER(id),
    token_hash varchar(255) NOT NULL UNIQUE,
    expires_at timestamptz NOT NULL,
    created_at timestamptz NOT NULL,
    revoked_at timestamptz
);

CREATE INDEX refresh_token_user_idx ON REFRESH_TOKEN(user_id);
CREATE INDEX refresh_token_expiry_idx ON REFRESH_TOKEN(expires_at);

CREATE EXTENSION IF NOT EXISTS pg_cron;

SELECT cron.schedule(
    'cleanup-expired-refresh-tokens',
    '*/15 * * * *',
    $$DELETE FROM REFRESH_TOKEN WHERE expires_at <= now()$$
);


CREATE TABLE MEMBERSHIP_INVITATION(
    id varchar(36) PRIMARY KEY,
    invitee_email varchar(50) NOT NULL,
    invitee_user_id varchar(36) REFERENCES APP_USER(id),
    intended_role varchar(50) NOT NULL,
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    created_by varchar(36) NOT NULL,
    created_at timestamptz NOT NULL,
    expires_at timestamptz NOT NULL,
    accepted_at timestamptz,
    revoked_at timestamptz
);

CREATE INDEX membership_invitation_expiry_idx ON MEMBERSHIP_INVITATION(expires_at);
CREATE INDEX membership_invitation_revoke_idx ON MEMBERSHIP_INVITATION(revoked_at);
CREATE INDEX membership_invitation_org_idx ON MEMBERSHIP_INVITATION(org_id);
CREATE INDEX membership_invitation_email_idx ON MEMBERSHIP_INVITATION(invitee_email);

CREATE TABLE AUDIT_LOG(
    id varchar(36) PRIMARY KEY,
    org_id varchar(36) ,
    actor_user_id varchar(36),
    action varchar(100) NOT NULL,
    resource_type varchar(100) NOT NULL,
    resource_id varchar(36),
    occurred_at timestamptz NOT NULL,
    details JSONB,
    description TEXT
);

CREATE INDEX audit_org_id_occured_at_idx ON AUDIT_LOG(org_id, occurred_at DESC);
CREATE INDEX audit_org_user_idx ON AUDIT_LOG(org_id, actor_user_id, occurred_at DESC);
CREATE INDEX audit_resource_idx ON AUDIT_LOG(resource_type, resource_id);