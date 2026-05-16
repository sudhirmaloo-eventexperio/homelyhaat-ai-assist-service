package com.homelyhaat.aiassist.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai-assist.providers")
public class ProviderRoutingProperties {

    private String textPrimary = "openai";
    private String textFallback = "gemini";
    private String imagePrimary = "openai";
    private String imageFallback = "gemini";

    public String getTextPrimary() {
        return textPrimary;
    }

    public void setTextPrimary(String textPrimary) {
        this.textPrimary = textPrimary;
    }

    public String getTextFallback() {
        return textFallback;
    }

    public void setTextFallback(String textFallback) {
        this.textFallback = textFallback;
    }

    public String getImagePrimary() {
        return imagePrimary;
    }

    public void setImagePrimary(String imagePrimary) {
        this.imagePrimary = imagePrimary;
    }

    public String getImageFallback() {
        return imageFallback;
    }

    public void setImageFallback(String imageFallback) {
        this.imageFallback = imageFallback;
    }
}
