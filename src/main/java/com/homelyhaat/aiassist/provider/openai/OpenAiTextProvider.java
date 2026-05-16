package com.homelyhaat.aiassist.provider.openai;

import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.homelyhaat.aiassist.config.OpenAiProperties;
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
public class OpenAiTextProvider implements AiTextProvider {

    private final OpenAiProperties openAiProperties;
    private final RestTemplate restTemplate;
    private final ExternalApiAuditService auditService;

    public OpenAiTextProvider(OpenAiProperties openAiProperties,
                              RestTemplate restTemplate,
                              ExternalApiAuditService auditService) {
        this.openAiProperties = openAiProperties;
        this.restTemplate = restTemplate;
        this.auditService = auditService;
    }

    @Override
    public AiProviderCode providerCode() {
        return AiProviderCode.OPENAI;
    }

    @Override
    public boolean isAvailable() {
        return openAiProperties.isConfigured();
    }

    @Override
    public TextGenerationResult generateListingAssist(TextGenerationRequest request) {
        String url = openAiProperties.getBaseUrl() + "/v1/chat/completions";
        JSONObject body = buildRequestBody(request);
        long started = System.currentTimeMillis();
        try {
            HttpHeaders headers = authHeaders();
            HttpEntity<String> entity = new HttpEntity<>(body.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordSuccess(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), request.getListingId(),
                    AiProviderCode.OPENAI, AiOperation.CHAT_COMPLETION, "POST", url, openAiProperties.getChatModel(),
                    body.toString(), response.getBody(), response.getStatusCode().value(), latency,
                    extractPromptTokens(response.getBody()), extractCompletionTokens(response.getBody()), null));
            return parseResponse(response.getBody());
        } catch (Exception e) {
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordFailure(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), request.getListingId(),
                    AiProviderCode.OPENAI, AiOperation.CHAT_COMPLETION, "POST", url, openAiProperties.getChatModel(),
                    body.toString(), null, null, latency, null, null, null), e.getMessage());
            throw new AiProviderException("OpenAI text generation failed", e);
        }
    }

    private JSONObject buildRequestBody(TextGenerationRequest request) {
        String attributeCatalog = formatAttributes(request.getAttributeDefinitions());
        String system = """
                You are a marketplace listing assistant for HomelyHaat (home-made products in India).
                Return ONLY valid JSON with keys:
                enhancedDescription (string, 2-4 sentences, no markdown),
                suggestedAttributeKeys (array of attributeKey strings chosen ONLY from the provided catalog).
                """;
        String user = "Product name: " + request.getProductName()
                + "\nHints: " + nullToEmpty(request.getProductHints())
                + "\nCategory: " + nullToEmpty(request.getCategoryValueKey())
                + "\nSubcategory: " + nullToEmpty(request.getSubcategoryValueKey())
                + "\nAttribute catalog:\n" + attributeCatalog;

        JSONObject body = new JSONObject();
        body.put("model", openAiProperties.getChatModel());
        body.put("temperature", 0.4);
        body.put("response_format", new JSONObject().put("type", "json_object"));
        body.put("messages", new JSONArray()
                .put(new JSONObject().put("role", "system").put("content", system))
                .put(new JSONObject().put("role", "user").put("content", user)));
        return body;
    }

    private TextGenerationResult parseResponse(String responseBody) {
        JSONObject root = new JSONObject(responseBody);
        String content = root.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");
        JSONObject parsed = new JSONObject(content);
        TextGenerationResult result = new TextGenerationResult();
        result.setProviderCode(AiProviderCode.OPENAI);
        result.setModelName(openAiProperties.getChatModel());
        result.setEnhancedDescription(parsed.optString("enhancedDescription", ""));
        JSONArray keys = parsed.optJSONArray("suggestedAttributeKeys");
        if (keys != null) {
            for (int i = 0; i < keys.length(); i++) {
                result.getSuggestedAttributeKeys().add(keys.getString(i));
            }
        }
        JSONObject usage = root.optJSONObject("usage");
        if (usage != null) {
            result.setPromptTokens(usage.optInt("prompt_tokens"));
            result.setCompletionTokens(usage.optInt("completion_tokens"));
        }
        return result;
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openAiProperties.getApiKey());
        return headers;
    }

    private static String formatAttributes(List<AttributeDefinitionSnapshotDto> definitions) {
        if (definitions == null || definitions.isEmpty()) {
            return "(none)";
        }
        return definitions.stream()
                .map(d -> "- " + d.getAttributeKey() + " (" + d.getAttributeLabel() + ", " + d.getAttributeType() + ")")
                .collect(Collectors.joining("\n"));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static Integer extractPromptTokens(String body) {
        if (body == null) {
            return null;
        }
        JSONObject usage = new JSONObject(body).optJSONObject("usage");
        return usage == null ? null : usage.optInt("prompt_tokens");
    }

    private static Integer extractCompletionTokens(String body) {
        if (body == null) {
            return null;
        }
        JSONObject usage = new JSONObject(body).optJSONObject("usage");
        return usage == null ? null : usage.optInt("completion_tokens");
    }
}
