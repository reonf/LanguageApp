-- One row per person who has called the API. Created just in time on their first authenticated request
-- (ADR 0009); identity comes from Auth0, the plan is ours.
CREATE TABLE users (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    -- The access token's `sub` claim, e.g. "auth0|65f1c...". The only link between Auth0 and our data.
    auth0_subject VARCHAR(255) NOT NULL UNIQUE,
    plan          VARCHAR(16)  NOT NULL DEFAULT 'FREE' CHECK (plan IN ('FREE', 'PRO')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
