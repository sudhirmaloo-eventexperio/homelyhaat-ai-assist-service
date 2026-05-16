package com.homelyhaat.aiassist.dto;

import java.util.List;
import java.util.UUID;

public class GeneratedArtifactDto {

    private UUID artifactId;
    private String artifactType;
    private String providerCode;
    private String modelName;
    private String contentText;
    private List<String> suggestedAttributeKeys;
    private String providerMediaUrl;
    private String mediaUrl;
    private UUID mediaId;
    private String mediaContentType;
    private int sortOrder;

    public UUID getArtifactId() {
        return artifactId;
    }

    public void setArtifactId(UUID artifactId) {
        this.artifactId = artifactId;
    }

    public String getArtifactType() {
        return artifactType;
    }

    public void setArtifactType(String artifactType) {
        this.artifactType = artifactType;
    }

    public String getProviderCode() {
        return providerCode;
    }

    public void setProviderCode(String providerCode) {
        this.providerCode = providerCode;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getContentText() {
        return contentText;
    }

    public void setContentText(String contentText) {
        this.contentText = contentText;
    }

    public List<String> getSuggestedAttributeKeys() {
        return suggestedAttributeKeys;
    }

    public void setSuggestedAttributeKeys(List<String> suggestedAttributeKeys) {
        this.suggestedAttributeKeys = suggestedAttributeKeys;
    }

    public String getProviderMediaUrl() {
        return providerMediaUrl;
    }

    public void setProviderMediaUrl(String providerMediaUrl) {
        this.providerMediaUrl = providerMediaUrl;
    }

    public String getMediaUrl() {
        return mediaUrl;
    }

    public void setMediaUrl(String mediaUrl) {
        this.mediaUrl = mediaUrl;
    }

    public UUID getMediaId() {
        return mediaId;
    }

    public void setMediaId(UUID mediaId) {
        this.mediaId = mediaId;
    }

    public String getMediaContentType() {
        return mediaContentType;
    }

    public void setMediaContentType(String mediaContentType) {
        this.mediaContentType = mediaContentType;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
