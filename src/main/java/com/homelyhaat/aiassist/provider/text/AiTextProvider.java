package com.homelyhaat.aiassist.provider.text;

import com.homelyhaat.aiassist.domain.AiProviderCode;

public interface AiTextProvider {

    AiProviderCode providerCode();

    boolean isAvailable();

    TextGenerationResult generateListingAssist(TextGenerationRequest request);
}
