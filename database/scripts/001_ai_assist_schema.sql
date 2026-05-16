-- HomelyHaat AI Assist Service — dedicated PostgreSQL schema (audit + generation jobs)

BEGIN;

CREATE SCHEMA IF NOT EXISTS ai_assist;

CREATE TABLE IF NOT EXISTS ai_assist.ai_generation_job (
    job_id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    idempotency_key         VARCHAR(128),
    seller_person_id        UUID NOT NULL,
    listing_id              UUID,
    listing_instance_id     UUID,
    variant_id              UUID,
    category_value_key      VARCHAR(150),
    subcategory_value_key   VARCHAR(150),
    job_type                VARCHAR(32) NOT NULL,
    status                  VARCHAR(32) NOT NULL,
    requested_image_count   INTEGER NOT NULL DEFAULT 0,
    include_description     BOOLEAN NOT NULL DEFAULT true,
    include_attributes      BOOLEAN NOT NULL DEFAULT true,
    product_name            VARCHAR(500),
    product_hints           TEXT,
    platform_charge_inr     NUMERIC(12, 2) NOT NULL DEFAULT 0,
    credits_debited_inr     NUMERIC(12, 2) NOT NULL DEFAULT 0,
    core_debit_reference    VARCHAR(128),
    admin_bypass            BOOLEAN NOT NULL DEFAULT false,
    error_message           TEXT,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at            TIMESTAMPTZ,
    CONSTRAINT uq_ai_job_idempotency UNIQUE (seller_person_id, idempotency_key)
);

CREATE INDEX IF NOT EXISTS idx_ai_job_seller_created ON ai_assist.ai_generation_job (seller_person_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_ai_job_listing ON ai_assist.ai_generation_job (listing_id, created_at DESC);

CREATE TABLE IF NOT EXISTS ai_assist.ai_generation_artifact (
    artifact_id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id                  UUID NOT NULL REFERENCES ai_assist.ai_generation_job(job_id),
    artifact_type           VARCHAR(32) NOT NULL,
    provider_code           VARCHAR(32),
    model_name              VARCHAR(128),
    content_text            TEXT,
    content_json            JSONB,
    media_url               TEXT,
    media_content_type      VARCHAR(64),
    sort_order              INTEGER NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_ai_artifact_job ON ai_assist.ai_generation_artifact (job_id, sort_order);

CREATE TABLE IF NOT EXISTS ai_assist.external_api_audit (
    audit_id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id                  UUID REFERENCES ai_assist.ai_generation_job(job_id),
    seller_person_id        UUID NOT NULL,
    listing_id              UUID,
    provider_code           VARCHAR(32) NOT NULL,
    operation               VARCHAR(64) NOT NULL,
    http_method             VARCHAR(16),
    request_url             TEXT,
    model_name              VARCHAR(128),
    request_payload_hash    VARCHAR(64),
    response_status_code    INTEGER,
    response_payload_hash   VARCHAR(64),
    latency_ms              INTEGER,
    prompt_tokens           INTEGER,
    completion_tokens       INTEGER,
    estimated_cost_usd      NUMERIC(12, 6),
    success                 BOOLEAN NOT NULL DEFAULT false,
    error_message           TEXT,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_external_audit_seller_time ON ai_assist.external_api_audit (seller_person_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_external_audit_job ON ai_assist.external_api_audit (job_id);

COMMIT;
