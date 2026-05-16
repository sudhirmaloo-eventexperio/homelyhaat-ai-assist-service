# AI provider setup and cost guide

## Recommended stack (quality vs cost)

| Use case | Primary (recommended) | Fallback | Approx. vendor cost |
|----------|----------------------|----------|---------------------|
| Description + attributes | **OpenAI `gpt-4o-mini`** | Gemini `gemini-1.5-flash` | ~$0.15 / 1M input tokens, ~$0.60 / 1M output |
| Product images | **OpenAI `dall-e-2` 512×512** | **Gemini Imagen `imagen-3.0-generate-002`** | OpenAI ~$0.018/image; Imagen per Google pricing |
| Local dev (no keys) | **STUB** providers | — | $0 |

HomelyHaat **platform charges** (debited from seller credits) are separate and configured in INR:

- `AI_ASSIST_PRICE_DESCRIPTION_INR` (default 5)
- `AI_ASSIST_PRICE_ATTRIBUTES_INR` (default 3)
- `AI_ASSIST_PRICE_IMAGE_INR` (default 15 per image)

Set platform prices above expected vendor cost + margin.

## OpenAI (ChatGPT)

1. Create an API key at [platform.openai.com](https://platform.openai.com/api-keys).
2. Store in AWS Secrets / env: `OPENAI_API_KEY` (never commit).
3. Enable: `OPENAI_ENABLED=true`
4. Models (defaults in `application.yml`):
   - Text: `OPENAI_CHAT_MODEL=gpt-4o-mini`
   - Images: `OPENAI_IMAGE_MODEL=dall-e-2`, `OPENAI_IMAGE_SIZE=512x512`

**Why gpt-4o-mini + dall-e-2:** Strong quality for listing copy; image cost is far lower than DALL·E 3 HD. Use DALL·E 3 only for premium tiers.

## Google Gemini

1. API key from [Google AI Studio](https://aistudio.google.com/apikey).
2. Env: `GEMINI_API_KEY`, `GEMINI_ENABLED=true`
3. Text: `GEMINI_TEXT_MODEL=gemini-1.5-flash` (very low cost, good JSON adherence with `responseMimeType: application/json`).

**Images:** `GEMINI_IMAGE_MODEL=imagen-3.0-generate-002` (Gemini Developer API `:predict`). Returns base64; core uploads to S3 when `AI_ASSIST_CORE_CLIENT_ENABLED=true`. Set `AI_IMAGE_PRIMARY_PROVIDER=gemini` to prefer Imagen over DALL·E.

## Secrets and rotation

| Secret | Service |
|--------|---------|
| `OPENAI_API_KEY` | ai-assist |
| `GEMINI_API_KEY` | ai-assist |
| `AI_ASSIST_SERVICE_API_KEY` | ai-assist (internal endpoints) |
| `AI_ASSIST_CORE_API_KEY` | ai-assist + backend-core (must match) |
| `JWT_PUBLIC_KEY_PATH` | ai-assist (same as other services) |

## Audit and PII

- Request/response bodies are **not** stored verbatim; SHA-256 hashes are stored in `ai_assist.external_api_audit`.
- Token usage and latency are stored for cost monitoring.
- Do not send buyer phone numbers or exact addresses in `productHints`.

## Swapping providers later

Implement `AiTextProvider` / `AiImageProvider` and register as Spring beans. Update `AI_TEXT_PRIMARY_PROVIDER` / `AI_IMAGE_PRIMARY_PROVIDER` — no REST contract changes.
