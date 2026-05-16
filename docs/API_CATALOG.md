# AI Assist Service — API Catalog

Base URL (local): `http://localhost:8087/ai-assist/`

All seller APIs require the standard HomelyHaat JWT (`Authorization: Bearer …`) plus usual client headers (`appId`, `deviceId`, etc.).

## Seller APIs

### POST `/listing-assist/quote`

Upfront platform charge before generation.

**Request**

```json
{
  "productName": "Masala Dosa",
  "includeDescription": true,
  "includeAttributes": true,
  "imageCount": 2
}
```

**Response `data`**

```json
{
  "totalChargeInr": 38.00,
  "availableCreditsInr": 120.00,
  "sufficientCredits": true,
  "adminBypass": false,
  "lineItems": [
    { "code": "AI_DESCRIPTION", "label": "AI description generation", "quantity": 1, "unitPriceInr": 5.00, "lineTotalInr": 5.00 },
    { "code": "AI_ATTRIBUTES", "label": "AI attribute suggestions", "quantity": 1, "unitPriceInr": 3.00, "lineTotalInr": 3.00 },
    { "code": "AI_IMAGE", "label": "AI product image", "quantity": 2, "unitPriceInr": 15.00, "lineTotalInr": 30.00 }
  ]
}
```

Pricing env vars: `AI_ASSIST_PRICE_DESCRIPTION_INR`, `AI_ASSIST_PRICE_ATTRIBUTES_INR`, `AI_ASSIST_PRICE_IMAGE_INR`.

**Admin bypass:** JWT user whose phone is in `ADMIN_PHONE_NUMBERS` (same as backend-core) gets `adminBypass: true`, `totalChargeInr: 0`, no credit debit. External API calls are still audited. Admin calls are rate-limited (`AI_ASSIST_ADMIN_RATE_LIMIT_*`).

---

### POST `/listing-assist/generate`

Debits credits (via core), calls AI providers, persists job + artifacts + audit rows.

**Request**

```json
{
  "idempotencyKey": "client-uuid-or-stable-key",
  "listingId": "optional-listing-uuid",
  "categoryValueKey": "HOME_COOKED_FOOD",
  "subcategoryValueKey": "BREAKFAST",
  "productName": "Masala Dosa",
  "productHints": "crispy, homestyle, no preservatives",
  "includeDescription": true,
  "includeAttributes": true,
  "imageCount": 2,
  "attributeDefinitions": [
    { "attributeKey": "SPICE_LEVEL", "attributeLabel": "Spice level", "attributeType": "SELECT", "required": true }
  ]
}
```

Pass `attributeDefinitions` from existing core API `GET /listing-attributes/...` so the model only suggests keys from your catalog.

**Response `data`**

```json
{
  "jobId": "uuid",
  "status": "COMPLETED",
  "platformChargeInr": 38.00,
  "creditsDebitedInr": 38.00,
  "adminBypass": false,
  "enhancedDescription": "...",
  "suggestedAttributeKeys": ["SPICE_LEVEL", "SERVING_SIZE"],
  "artifacts": [
    { "artifactType": "DESCRIPTION", "contentText": "...", "providerCode": "OPENAI", "sortOrder": 0 },
    { "artifactType": "SUGGESTED_ATTRIBUTES", "suggestedAttributeKeys": ["SPICE_LEVEL"], "sortOrder": 1 },
    { "artifactType": "IMAGE", "mediaUrl": "https://...", "mediaContentType": "image/png", "sortOrder": 10 }
  ]
}
```

**Errors**

| HTTP | When |
|------|------|
| 402 | Insufficient Creator Credits |
| 400 | Validation / bad input |
| 401 | Missing/invalid JWT |

Repeat `generate` with the same `idempotencyKey` returns the original job (no double debit).

---

### GET `/listing-assist/jobs/{jobId}`

Poll or reload a completed job for the authenticated seller.

---

## Internal APIs (service-to-service)

Header: `X-Homelyhaat-Service-Api-Key: <AI_ASSIST_SERVICE_API_KEY>`

| Method | Path |
|--------|------|
| GET | `/internal/jobs/{jobId}/sellers/{sellerPersonId}` |
| GET | `/internal/jobs/{jobId}/audit` |

## Core internal APIs (called by this service)

Header: `X-Homelyhaat-Service-Api-Key: <AI_ASSIST_CORE_API_KEY>` (must match `ai-assist.integration.service-api-key` on core)

| Method | Path |
|--------|------|
| GET | `/homelyhaat/internal/ai-assist/sellers/{sellerPersonId}/credits/balance` |
| POST | `/homelyhaat/internal/ai-assist/sellers/{sellerPersonId}/credits/debit` |

Debit body: `{ "jobId", "idempotencyKey", "amountInr", "description" }`.
