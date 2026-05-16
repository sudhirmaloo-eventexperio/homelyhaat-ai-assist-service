# homelyhaat-ai-assist-service

Standalone microservice for **listing AI assist**: enhanced descriptions, applicable attribute suggestions, and product images. Charges sellers via **Creator Credits** (debited through backend-core). Every external LLM/image API call is audited in PostgreSQL schema `ai_assist`.

## Admin phone bypass

Use the same `ADMIN_PHONE_NUMBERS` env as backend-core. Admin JWT users skip Creator Credit debit; OpenAI/Gemini calls still run and are written to `external_api_audit`. Per-admin rate limit: `AI_ASSIST_ADMIN_RATE_LIMIT_*` (default 30 requests / hour).

Apply migration `database/scripts/002_ai_assist_admin_bypass.sql` on existing DBs.

## Quick start (local)

1. Apply DB migration: `database/scripts/001_ai_assist_schema.sql`
2. Copy `env.local.example` → `env.local` and set DB + JWT public key
3. Providers (default stub): `OPENAI_ENABLED=false`, `GEMINI_ENABLED=false`. For real AI set keys only:
   `OPENAI_API_KEY` + `OPENAI_ENABLED=true`, and/or `GEMINI_API_KEY` + `GEMINI_ENABLED=true`
4. Optional core credits: set `AI_ASSIST_CORE_CLIENT_ENABLED=true` and matching `AI_ASSIST_CORE_API_KEY` on **both** this service and backend-core (`ai-assist.integration.service-api-key`)
5. Run: `set -a && source ./env.local && set +a && mvn spring-boot:run`

Health: `http://localhost:8087/ai-assist/actuator/health`

## Docs

- [API catalog](docs/API_CATALOG.md)
- [Provider cost guide](docs/AI_PROVIDER_COST_GUIDE.md)
- [UI integration](docs/AI_ASSIST_UI_INTEGRATION.md)

## Architecture

```
UI (JWT) → ai-assist-service → OpenAI / Gemini adapters
                ↓
         ai_assist DB (jobs, artifacts, external_api_audit)
                ↓
         backend-core /internal/ai-assist/.../credits (API key)
                ↓
         Seller credits + ledger (payment schema)
```

Provider implementations are swappable (`AiTextProvider`, `AiImageProvider`) without changing public REST contracts.
