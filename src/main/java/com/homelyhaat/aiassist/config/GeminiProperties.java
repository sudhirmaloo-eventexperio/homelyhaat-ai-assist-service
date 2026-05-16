package com.homelyhaat.aiassist.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai-assist.gemini")
public class GeminiProperties {

    private boolean enabled;
    private String apiKey;
    private String baseUrl = "https://generativelanguage.googleapis.com";
    private String textModel = "gemini-1.5-flash";
    /** Gemini Developer API; use imagen-3.0-generate-002 (001 is not on this API). */
    private String imageModel = "imagen-3.0-generate-002";
    private String imageAspectRatio = "1:1";
    private int imageSampleCount = 1;

    public boolean isConfigured() {
        return enabled && apiKey != null && !apiKey.isBlank();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getTextModel() {
        return textModel;
    }

    public void setTextModel(String textModel) {
        this.textModel = textModel;
    }

    public String getImageModel() {
        return imageModel;
    }

    public void setImageModel(String imageModel) {
        this.imageModel = imageModel;
    }

    public String getImageAspectRatio() {
        return imageAspectRatio;
    }

    public void setImageAspectRatio(String imageAspectRatio) {
        this.imageAspectRatio = imageAspectRatio;
    }

    public int getImageSampleCount() {
        return imageSampleCount;
    }

    public void setImageSampleCount(int imageSampleCount) {
        this.imageSampleCount = imageSampleCount;
    }
}
