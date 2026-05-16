package com.homelyhaat.aiassist.provider.stub;

import org.springframework.stereotype.Component;

import com.homelyhaat.aiassist.domain.AiProviderCode;
import com.homelyhaat.aiassist.provider.image.AiImageProvider;
import com.homelyhaat.aiassist.provider.image.ImageGenerationRequest;
import com.homelyhaat.aiassist.provider.image.ImageGenerationResult;

@Component
public class StubAiImageProvider implements AiImageProvider {

    private static final String PLACEHOLDER =
            "https://placehold.co/512x512/png?text=HomelyHaat+AI+Product";

    @Override
    public AiProviderCode providerCode() {
        return AiProviderCode.STUB;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public ImageGenerationResult generateProductImage(ImageGenerationRequest request) {
        ImageGenerationResult result = new ImageGenerationResult();
        result.setProviderCode(AiProviderCode.STUB);
        result.setModelName("stub-image-v1");
        result.setImageUrl(PLACEHOLDER + "+" + request.getImageIndex());
        result.setRevisedPrompt("stub product photo for " + request.getProductName());
        return result;
    }
}
