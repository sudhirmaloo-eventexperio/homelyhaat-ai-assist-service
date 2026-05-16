package com.homelyhaat.aiassist.provider.gemini;

import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.homelyhaat.aiassist.config.GeminiProperties;
import com.homelyhaat.aiassist.domain.AiOperation;
import com.homelyhaat.aiassist.domain.AiProviderCode;
import com.homelyhaat.aiassist.dto.AttributeDefinitionSnapshotDto;
import com.homelyhaat.aiassist.exception.AiProviderException;
import com.homelyhaat.aiassist.provider.text.AiTextProvider;
import com.homelyhaat.aiassist.provider.text.TextGenerationRequest;
import com.homelyhaat.aiassist.provider.text.TextGenerationResult;
import com.homelyhaat.aiassist.service.ExternalApiAuditService;
import com.homelyhaat.aiassist.service.ExternalApiAuditService.AuditContext;

@Component
public class GeminiTextProvider implements AiTextProvider {

    private final GeminiProperties geminiProperties;
    private final RestTemplate restTemplate;
    private final ExternalApiAuditService auditService;

    public GeminiTextProvider(GeminiProperties geminiProperties,
                              RestTemplate restTemplate,
                              ExternalApiAuditService auditService) {
        this.geminiProperties = geminiProperties;
        this.restTemplate = restTemplate;
        this.auditService = auditService;
    }

    @Override
    public AiProviderCode providerCode() {
        return AiProviderCode.GEMINI;
    }

    @Override
    public boolean isAvailable() {
        return geminiProperties.isConfigured();
    }

    @Override
    public TextGenerationResult generateListingAssist(TextGenerationRequest request) {
        String url = UriComponentsBuilder.fromHttpUrl(geminiProperties.getBaseUrl())
                .path("/v1beta/models/")
                .path(geminiProperties.getTextModel())
                .path(":generateContent")
                .queryParam("key", geminiProperties.getApiKey())
                .toUriString();

        JSONObject body = buildRequestBody(request);
        long started = System.currentTimeMillis();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(body.toString(), headers),
                    String.class);
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordSuccess(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), request.getListingId(),
                    AiProviderCode.GEMINI, AiOperation.CHAT_COMPLETION, "POST", url, geminiProperties.getTextModel(),
                    body.toString(), response.getBody(), response.getStatusCode().value(), latency,
                    null, null, null));
            return parseResponse(response.getBody());
        } catch (Exception e) {
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordFailure(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), request.getListingId(),
                    AiProviderCode.GEMINI, AiOperation.CHAT_COMPLETION, "POST", url, geminiProperties.getTextModel(),
                    body.toString(), null, null, latency, null, null, null), e.getMessage());
            throw new AiProviderException("Gemini text generation failed", e);
        }
    }

    private JSONObject buildRequestBody(TextGenerationRequest request) {
        String prompt = """
                Return ONLY JSON: {"enhancedDescription":"...","suggestedAttributeKeys":["..."]}
                Product: %s
                Hints: %s
                Category: %s / %s
                Attributes (pick keys only from this list):
                %s
                """.formatted(
                request.getProductName(),
                nullToEmpty(request.getProductHints()),
                nullToEmpty(request.getCategoryValueKey()),
                nullToEmpty(request.getSubcategoryValueKey()),
                formatAttributes(request.getAttributeDefinitions()));

        JSONObject part = new JSONObject().put("text", prompt);
        JSONObject content = new JSONObject().put("parts", new JSONArray().put(part));
        return new JSONObject()
                .put("contents", new JSONArray().put(content))
                .put("generationConfig", new JSONObject()
                        .put("temperature", 0.4)
                        .put("responseMimeType", "application/json"));
    }

    private TextGenerationResult parseResponse(String responseBody) {
        JSONObject root = new JSONObject(responseBody);
        String text = root.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text");
        JSONObject parsed = new JSONObject(text);
        TextGenerationResult result = new TextGenerationResult();
        result.setProviderCode(AiProviderCode.GEMINI);
        result.setModelName(geminiProperties.getTextModel());
        result.setEnhancedDescription(parsed.optString("enhancedDescription", ""));
        JSONArray keys = parsed.optJSONArray("suggestedAttributeKeys");
        if (keys != null) {
            for (int i = 0; i < keys.length(); i++) {
                result.getSuggestedAttributeKeys().add(keys.getString(i));
            }
        }
        return result;
    }

    private static String formatAttributes(java.util.List<AttributeDefinitionSnapshotDto> definitions) {
        if (definitions == null || definitions.isEmpty()) {
            return "(none)";
        }
        return definitions.stream()
                .map(d -> d.getAttributeKey())
                .collect(Collectors.joining(", "));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
