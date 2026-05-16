# AI Assist — UI integration

## Flow

1. User enters product name (+ optional hints) on create/edit listing or variant.
2. UI loads attribute catalog from core: `GET /listing-attributes/category/{category}/subcategory/{subcategory}`.
3. UI calls **`POST /ai-assist/listing-assist/quote`** with `imageCount` (0–3) → show line items and “Pay ₹X from Creator Credits”.
4. If `sufficientCredits === false`, block generate and link to credit purchase.
5. On confirm, **`POST /ai-assist/listing-assist/generate`** with same flags + `attributeDefinitions` + stable `idempotencyKey`.
6. Map response:
   - `enhancedDescription` → description field (editable)
   - `suggestedAttributeKeys` → pre-select attribute chips
   - `artifacts` where `artifactType === IMAGE` → image picker (user selects 1+ for listing/variant; video not supported in v1)

## Direct vs BFF

v1: mobile/web may call **ai-assist-service** directly with JWT (same as fulfillment service pattern).

Optional later: thin BFF on backend-core (`/listing/ai-assist/...`) if you want a single origin — not required for v1.

## Image URLs

OpenAI returns **temporary HTTPS URLs** (expire). For production, download and upload to HomelyHaat media (S3) before the user saves the listing. v1 can show URLs for preview only with a “save listing soon” warning.

## Feature flags

Run ai-assist only when service is deployed. No core feature flag in v1; gate in client config if needed.

## Example quote request

```http
POST /ai-assist/listing-assist/quote
Authorization: Bearer <jwt>
Content-Type: application/json

{
  "productName": "Homemade Mango Pickle",
  "includeDescription": true,
  "includeAttributes": true,
  "imageCount": 3
}
```

Expected charge: 5 + 3 + (3 × 15) = **₹53** with defaults.
