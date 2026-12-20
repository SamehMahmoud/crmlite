CREATE TABLE LEAD_ASSIGNMENT_STATE(
    org_id varchar(36) PRIMARY KEY REFERENCES ORGANIZATION(id),
    last_assigned_user_id varchar(36) REFERENCES APP_USER(id),
    update_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION assign_lead_round_robin(
    p_lead_id varchar(36),
    p_org_id varchar(36)
)
RETURNS varchar(36)
LANGUAGE plpgsql
AS $$
    DECLARE next_user_id varchar(36);
BEGIN
    --- Validate lead & org IDs
    IF NOT EXISTS(
        SELECT 1 
        FROM LEAD
        WHERE id = p_lead_id
        AND org_id = p_org_id
        AND assignee_user_id IS NULL
    )
    THEN
        RAISE EXCEPTION 'Lead % not found in organization % ! or already assigned'
            , p_lead_id , p_org_id;
    END IF;

    --- Initialize lead_assignment_state to ensure it exists
    INSERT INTO LEAD_ASSIGNMENT_STATE(org_id,last_assigned_user_id, update_at)
    VALUES(p_org_id, NULL, NOW())
    ON CONFLICT(org_id) DO NOTHING;

    --- Find next member
    SELECT COALESCE((
        SELECT u.user_id
        FROM USER_ORG u
        WHERE u.org_id = s.org_id
        AND u.role = 'MEMBER'
        AND u.user_id > s.last_assigned_user_id
        ORDER BY u.user_id
        LIMIT 1
    ),
    (SELECT u.user_id
            FROM user_org u
            WHERE u.org_id = s.org_id
              AND u.role = 'MEMBER'
            ORDER BY u.user_id
            LIMIT 1))
    INTO next_user_id
    FROM LEAD_ASSIGNMENT_STATE s
    WHERE s.org_id = p_org_id
    FOR UPDATE OF s;

    IF next_user_id IS NULL THEN
        RETURN NULL;
    END IF;

    --- Update Lead.assignee_user_id
    UPDATE LEAD
    SET assignee_user_id = next_user_id
    WHERE LEAD.id = p_lead_id
    AND LEAD.org_id = p_org_id
    AND LEAD.assignee_user_id IS NULL;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Lead % is already assigned or cannot be updated', p_lead_id;
    END IF;

    --- Update lead_assignment_state
    UPDATE LEAD_ASSIGNMENT_STATE 
    SET last_assigned_user_id = next_user_id,
    update_at = NOW()
    WHERE LEAD_ASSIGNMENT_STATE.org_id = p_org_id;

    RETURN next_user_id;


END;
$$;