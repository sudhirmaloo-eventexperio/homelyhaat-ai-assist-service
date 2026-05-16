package com.homelyhaat.aiassist.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai-assist")
public class AiAssistProperties {

    private String serviceApiKey;
    private int maxImagesPerRequest = 3;

    public String getServiceApiKey() {
        return serviceApiKey;
    }

    public void setServiceApiKey(String serviceApiKey) {
        this.serviceApiKey = serviceApiKey;
    }

    public int getMaxImagesPerRequest() {
        return maxImagesPerRequest;
    }

    public void setMaxImagesPerRequest(int maxImagesPerRequest) {
        this.maxImagesPerRequest = maxImagesPerRequest;
    }
}
