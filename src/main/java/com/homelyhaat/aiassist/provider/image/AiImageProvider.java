package com.homelyhaat.aiassist.provider.image;

import com.homelyhaat.aiassist.domain.AiProviderCode;

public interface AiImageProvider {

    AiProviderCode providerCode();

    boolean isAvailable();

    ImageGenerationResult generateProductImage(ImageGenerationRequest request);
}
