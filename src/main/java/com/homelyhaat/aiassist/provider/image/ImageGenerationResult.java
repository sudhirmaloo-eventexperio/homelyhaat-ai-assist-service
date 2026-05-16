package com.homelyhaat.aiassist.provider.image;

import com.homelyhaat.aiassist.domain.AiProviderCode;

public class ImageGenerationResult {

    private AiProviderCode providerCode;
    private String modelName;
    private String imageUrl;
    /** Populated by Gemini Imagen (base64); uploaded to S3 via core when configured. */
    private String imageBase64;
    private String imageMimeType = "image/png";
    private String revisedPrompt;

    public AiProviderCode getProviderCode() {
        return providerCode;
    }

    public void setProviderCode(AiProviderCode providerCode) {
        this.providerCode = providerCode;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getImageBase64() {
        return imageBase64;
    }

    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
    }

    public String getImageMimeType() {
        return imageMimeType;
    }

    public void setImageMimeType(String imageMimeType) {
        this.imageMimeType = imageMimeType;
    }

    public String getRevisedPrompt() {
        return revisedPrompt;
    }

    public void setRevisedPrompt(String revisedPrompt) {
        this.revisedPrompt = revisedPrompt;
    }
}
