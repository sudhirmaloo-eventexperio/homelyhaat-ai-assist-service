package com.homelyhaat.aiassist.provider.openai;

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
import com.homelyhaat.aiassist.exception.AiProviderException;
import com.homelyhaat.aiassist.provider.image.AiImageProvider;
import com.homelyhaat.aiassist.provider.image.ImageGenerationRequest;
import com.homelyhaat.aiassist.provider.image.ImageGenerationResult;
import com.homelyhaat.aiassist.service.ExternalApiAuditService;
import com.homelyhaat.aiassist.service.ExternalApiAuditService.AuditContext;

@Component
public class OpenAiImageProvider implements AiImageProvider {

    private final OpenAiProperties openAiProperties;
    private final RestTemplate restTemplate;
    private final ExternalApiAuditService auditService;

    public OpenAiImageProvider(OpenAiProperties openAiProperties,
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
    public ImageGenerationResult generateProductImage(ImageGenerationRequest request) {
        String url = openAiProperties.getBaseUrl() + "/v1/images/generations";
        String prompt = "Professional product photo, clean background, appetizing, "
                + request.getProductName() + ". " + nullToEmpty(request.getProductHints());
        JSONObject body = new JSONObject();
        body.put("model", openAiProperties.getImageModel());
        body.put("prompt", prompt);
        body.put("size", openAiProperties.getImageSize());
        body.put("n", 1);

        long started = System.currentTimeMillis();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAiProperties.getApiKey());
            ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(body.toString(), headers),
                    String.class);
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordSuccess(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), null,
                    AiProviderCode.OPENAI, AiOperation.IMAGE_GENERATION, "POST", url, openAiProperties.getImageModel(),
                    body.toString(), response.getBody(), response.getStatusCode().value(), latency,
                    null, null, null));
            return parseResponse(response.getBody());
        } catch (Exception e) {
            int latency = (int) (System.currentTimeMillis() - started);
            auditService.recordFailure(new AuditContext(
                    request.getJobId(), request.getSellerPersonId(), null,
                    AiProviderCode.OPENAI, AiOperation.IMAGE_GENERATION, "POST", url, openAiProperties.getImageModel(),
                    body.toString(), null, null, latency, null, null, null), e.getMessage());
            throw new AiProviderException("OpenAI image generation failed", e);
        }
    }

    private ImageGenerationResult parseResponse(String responseBody) {
        JSONObject root = new JSONObject(responseBody);
        JSONObject data = root.getJSONArray("data").getJSONObject(0);
        ImageGenerationResult result = new ImageGenerationResult();
        result.setProviderCode(AiProviderCode.OPENAI);
        result.setModelName(openAiProperties.getImageModel());
        result.setImageUrl(data.getString("url"));
        result.setRevisedPrompt(data.optString("revised_prompt", null));
        return result;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
