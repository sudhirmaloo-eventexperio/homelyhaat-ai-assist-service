package com.homelyhaat.aiassist.client;

import java.util.UUID;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.evxperio.common.logging.CommonLogger;
import com.homelyhaat.aiassist.config.CoreCommerceClientProperties;
import com.homelyhaat.aiassist.web.filter.InternalServiceApiKeyFilter;
import com.homelyhaat.common.dto.APIResponse;

@Component
public class CoreMediaPersistClient {

    private static final CommonLogger logger = new CommonLogger(CoreMediaPersistClient.class);

    private final RestTemplate restTemplate;
    private final CoreCommerceClientProperties properties;

    public CoreMediaPersistClient(RestTemplate restTemplate, CoreCommerceClientProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public CoreMediaPersistResponse persistAiImage(UUID sellerPersonId, String providerImageUrl,
                                                   String imageBase64, String contentType) {
        if (!properties.isEnabled()) {
            return null;
        }
        boolean hasUrl = providerImageUrl != null && !providerImageUrl.isBlank();
        boolean hasBase64 = imageBase64 != null && !imageBase64.isBlank();
        if (!hasUrl && !hasBase64) {
            return null;
        }
        if (hasUrl && providerImageUrl.contains("placehold.co")) {
            return null;
        }
        String url = properties.getBaseUrl() + "/internal/ai-assist/sellers/" + sellerPersonId + "/media/from-url";
        CoreMediaPersistRequest body = new CoreMediaPersistRequest();
        if (hasUrl) {
            body.setSourceUrl(providerImageUrl);
        }
        if (hasBase64) {
            body.setSourceBase64(imageBase64);
            body.setContentType(contentType != null ? contentType : "image/png");
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (properties.getApiKey() != null && !properties.getApiKey().isBlank()) {
                headers.set(InternalServiceApiKeyFilter.HEADER_NAME, properties.getApiKey());
            }
            ResponseEntity<APIResponse<CoreMediaPersistResponse>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    new ParameterizedTypeReference<APIResponse<CoreMediaPersistResponse>>() {
                    });
            APIResponse<CoreMediaPersistResponse> api = response.getBody();
            if (api != null && api.getData() != null) {
                return api.getData();
            }
        } catch (Exception e) {
            logger.warn("Failed to persist AI image to S3 via core - sellerPersonId: {}, error: {}",
                    sellerPersonId, e.getMessage());
        }
        return null;
    }

    public static class CoreMediaPersistRequest {
        private String sourceUrl;
        private String sourceBase64;
        private String contentType;

        public String getSourceUrl() {
            return sourceUrl;
        }

        public void setSourceUrl(String sourceUrl) {
            this.sourceUrl = sourceUrl;
        }

        public String getSourceBase64() {
            return sourceBase64;
        }

        public void setSourceBase64(String sourceBase64) {
            this.sourceBase64 = sourceBase64;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
    }

    public static class CoreMediaPersistResponse {
        private UUID mediaId;
        private String mediaUrl;

        public UUID getMediaId() {
            return mediaId;
        }

        public void setMediaId(UUID mediaId) {
            this.mediaId = mediaId;
        }

        public String getMediaUrl() {
            return mediaUrl;
        }

        public void setMediaUrl(String mediaUrl) {
            this.mediaUrl = mediaUrl;
        }
    }
}
