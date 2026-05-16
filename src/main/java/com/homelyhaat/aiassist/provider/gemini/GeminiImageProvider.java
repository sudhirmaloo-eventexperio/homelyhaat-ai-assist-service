package com.homelyhaat.aiassist.provider.gemini;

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
import com.homelyhaat.aiassist.exception.AiProviderException;
import com.homelyhaat.aiassist.provider.image.AiImageProvider;
import com.homelyhaat.aiassist.provider.image.ImageGenerationRequest;
import com.homelyhaat.aiassist.provider.image.ImageGenerationResult;
import com.homelyhaat.aiassist.service.ExternalApiAuditService;
import com.homelyhaat.aiassist.service.ExternalApiAuditService.AuditContext;

@Component
public class GeminiImageProvider implements AiImageProvider {

    private final GeminiProperties geminiProperties;
    private final RestTemplate restTemplate;
    private final ExternalApiAuditService auditService;

    public GeminiImageProvider(GeminiProperties geminiProperties,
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
    public ImageGenerationResult generateProductImage(ImageGenerationRequest request) {
        String url = UriComponentsBuilder.fromHttpUrl(geminiProperties.getBaseUrl())
                .path("/v1beta/models/")
                .path(geminiProperties.getImageModel())
                .path(":predict")
                .queryParam("key", geminiProperties.getApiKey())
                .toUriString();

        String prompt = "Professional product photo, clean background, appetizing, "
                + request.getProductName() + ". " + nullToEmpty(request.getProductHints());
        JSONObject body = buildRequestBody(prompt);

        long started = System.currentTimeMillis();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    url, new HttpEntity<>(body.toString(), headers), String.class);
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordSuccess(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), null,
                    AiProviderCode.GEMINI, AiOperation.IMAGE_GENERATION, "POST", url,
                    geminiProperties.getImageModel(), body.toString(),
                    redactImageResponse(response.getBody()), response.getStatusCode().value(), latency,
                    null, null, null));
            return GeminiImagenResponseParser.parse(response.getBody(), geminiProperties.getImageModel());
        } catch (Exception e) {
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordFailure(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), null,
                    AiProviderCode.GEMINI, AiOperation.IMAGE_GENERATION, "POST", url,
                    geminiProperties.getImageModel(), body.toString(),
                    null, null, latency, null, null, null), e.getMessage());
            throw new AiProviderException("Gemini image generation failed", e);
        }
    }

    private JSONObject buildRequestBody(String prompt) {
        JSONObject instance = new JSONObject().put("prompt", prompt);
        JSONObject parameters = new JSONObject()
                .put("sampleCount", geminiProperties.getImageSampleCount())
                .put("aspectRatio", geminiProperties.getImageAspectRatio());
        return new JSONObject()
                .put("instances", new JSONArray().put(instance))
                .put("parameters", parameters);
    }

    private static String redactImageResponse(String responseBody) {
        if (responseBody == null) {
            return null;
        }
        return responseBody.replaceAll("\"bytesBase64Encoded\"\\s*:\\s*\"[^\"]+\"",
                "\"bytesBase64Encoded\":\"[REDACTED]\"");
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
