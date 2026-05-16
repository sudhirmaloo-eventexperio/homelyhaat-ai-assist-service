-- Admin bypass flag on generation jobs (no seller credit debit; external API audit still recorded)

BEGIN;

ALTER TABLE ai_assist.ai_generation_job
    ADD COLUMN IF NOT EXISTS admin_bypass BOOLEAN NOT NULL DEFAULT false;

COMMIT;
