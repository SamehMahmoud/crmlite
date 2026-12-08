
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


----------------------------------- Organization membership---------------------------
CREATE TABLE MEMBERSHIP_INVITATION(
    id varchar(36) PRIMARY KEY,
    invitee_email varchar(50) NOT NULL,
    invitee_user_id varchar(36) REFERENCES APP_USER(id),
    intended_role varchar(50) NOT NULL,
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    created_by varchar(36) NOT NULL REFERENCES APP_USER(id),
    created_at timestamptz NOT NULL ,
    expires_at timestamptz NOT NULL,
    status varchar(20) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT invitation_valid_date CHECK (expires_at > created_at),
    CONSTRAINT invitation_valid_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'REVOKED', 'EXPIRED'))
);

---- Prevent doublication-------------
CREATE UNIQUE INDEX membership_invitation_pending_email_unique_idx
ON MEMBERSHIP_INVITATION (org_id, invitee_email)
WHERE status = 'PENDING';

-- for a user who is registered after the invitation was sent
CREATE INDEX membership_pending_invitation_invitee_email 
ON MEMBERSHIP_INVITATION(invitee_email, expires_at) WHERE status = 'PENDING';

-- for a user who is already registered
CREATE INDEX membership_pending_invitation_invitee_id
ON MEMBERSHIP_INVITATION(invitee_user_id, expires_at) WHERE status = 'PENDING'; 

-- for organization owner/admins
CREATE INDEX membership_invitation_org_idx ON MEMBERSHIP_INVITATION(org_id); 


---------------------------- Audit logging -----------------------------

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


--------------------------- CONTACT --------------------------------------------

CREATE TABLE ADDRESS(
    id varchar(36) PRIMARY KEY,
    country varchar(50) NOT NULL,
    state varchar(50),
    city varchar(100),
    district varchar(50),
    street varchar(50),
    buildingNumber varchar(10),
    floorNumber varchar(10),
    flatNumber varchar(10),
    postalCode varchar(20),
    latitude DECIMAL,
    longitude DECIMAL
);

CREATE TABLE COMPANY(
    id varchar(36) PRIMARY KEY,
    name varchar(100) NOT NULL,
    commercial_number varchar(50),
    tax_number varchar(50),
    business_category varchar(50),
    sic_code varchar(50),
    phone varchar(50),
    fax varchar(50),
    email varchar(100),
    website varchar(100),
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    created_by varchar(36) REFERENCES APP_USER(id),
    created_at timestamptz NOT NULL
);

CREATE INDEX company_organization_idx ON COMPANY(org_id);

CREATE TABLE COMPANY_ADDRESS(
    branch_name varchar(50),
    company_id varchar(36) REFERENCES COMPANY(id),
    address_id varchar(36) REFERENCES ADDRESS(id),
    created_by varchar(36) REFERENCES APP_USER(id),
    created_at timestamptz NOT NULL,
    PRIMARY KEY (company_id, address_id)
);

CREATE TABLE CONTACT(
    id varchar(36) PRIMARY KEY,
    first_name varchar(50),
    last_name varchar(50) NOT NULL,
    pre_name_title varchar(20),
    gender varchar(10),
    birth_date timestamptz,
    phone varchar(40),
    email varchar(100),
    other_contact_info JSONB,
    notes TEXT[] NOT NULL DEFAULT ARRAY[]::TEXT[],
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    primary_address_id varchar(36) REFERENCES ADDRESS(id),
    secondary_address_id varchar(36) REFERENCES ADDRESS(id),
    company_id varchar(36) REFERENCES COMPANY(id),
    job_title varchar(100),
    created_by varchar(36) REFERENCES APP_USER(id),
    created_at timestamptz NOT NULL
);

CREATE INDEX contact_organization_idx ON CONTACT(org_id);


---------------------------- Lead -----------------------------


CREATE TABLE LEAD_SOURCE(
    id varchar(36) PRIMARY KEY,
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    name varchar (50) NOT NULL,
    type varchar(50) NOT NULL,
    created_at timestamptz NOT NULL
);

CREATE INDEX lead_src_org_idx ON LEAD_SOURCE(id, org_id);

CREATE TABLE LEAD_FORM(
    id varchar(36) PRIMARY KEY REFERENCES LEAD_SOURCE(id),
    form_name varchar(50) NOT NULL,
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    form_title varchar(50),
    fields JSONB NOT NULL,
    created_by varchar(36) NOT NULL REFERENCES APP_USER(id),
    created_at timestamptz NOT NULL,
    expires_at timestamptz,
    active BOOLEAN NOT NULL
);

CREATE INDEX form_org_idx ON LEAD_FORM(org_id, created_at DESC);
CREATE UNIQUE INDEX form_name_unique_idx ON LEAD_FORM(org_id, form_name);

CREATE TABLE LEAD(
    id varchar(36) PRIMARY KEY,
    name varchar(200) NOT NULL,
    status varchar(50) NOT NULL,
    org_id varchar(36) NOT NULL REFERENCES ORGANIZATION(id),
    company_name varchar(100),
    job_title varchar(100),
    phone varchar(20),
    email varchar(100),
    website varchar(50),    
    created_by varchar(36) REFERENCES APP_USER(id),
    created_at timestamptz NOT NULL,
    intrest varchar(200),
    budget NUMERIC(15, 2),
    extra_attributes JSONB,
    assignee_user_id varchar(36) REFERENCES APP_USER(id),
    lead_source_id varchar(36) NOT NULL REFERENCES LEAD_SOURCE(id)
);

CREATE INDEX lead_org_idx ON LEAD(org_id, status);
CREATE INDEX lead_org_assignee_idx ON LEAD(org_id, assignee_user_id);
CREATE INDEX lead_source_id_idx ON LEAD(lead_source_id);




