package com.homelyhaat.aiassist.provider;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.homelyhaat.aiassist.config.ProviderRoutingProperties;
import com.homelyhaat.aiassist.domain.AiProviderCode;
import com.homelyhaat.aiassist.provider.image.AiImageProvider;
import com.homelyhaat.aiassist.provider.text.AiTextProvider;

@Component
public class AiProviderRouter {

    private final Map<AiProviderCode, AiTextProvider> textProviders;
    private final Map<AiProviderCode, AiImageProvider> imageProviders;
    private final ProviderRoutingProperties routingProperties;

    public AiProviderRouter(List<AiTextProvider> textProviderList,
                            List<AiImageProvider> imageProviderList,
                            ProviderRoutingProperties routingProperties) {
        this.routingProperties = routingProperties;
        this.textProviders = new EnumMap<>(AiProviderCode.class);
        for (AiTextProvider provider : textProviderList) {
            textProviders.put(provider.providerCode(), provider);
        }
        this.imageProviders = new EnumMap<>(AiProviderCode.class);
        for (AiImageProvider provider : imageProviderList) {
            imageProviders.put(provider.providerCode(), provider);
        }
    }

    public AiTextProvider resolveTextProvider() {
        return resolveText(AiProviderCode.fromConfig(routingProperties.getTextPrimary()),
                AiProviderCode.fromConfig(routingProperties.getTextFallback()));
    }

    public AiImageProvider resolveImageProvider() {
        return resolveImage(AiProviderCode.fromConfig(routingProperties.getImagePrimary()),
                AiProviderCode.fromConfig(routingProperties.getImageFallback()));
    }

    private AiTextProvider resolveText(AiProviderCode primary, AiProviderCode fallback) {
        AiTextProvider primaryProvider = textProviders.get(primary);
        if (primaryProvider != null && primaryProvider.isAvailable()) {
            return primaryProvider;
        }
        AiTextProvider fallbackProvider = textProviders.get(fallback);
        if (fallbackProvider != null && fallbackProvider.isAvailable()) {
            return fallbackProvider;
        }
        return textProviders.get(AiProviderCode.STUB);
    }

    private AiImageProvider resolveImage(AiProviderCode primary, AiProviderCode fallback) {
        AiImageProvider primaryProvider = imageProviders.get(primary);
        if (primaryProvider != null && primaryProvider.isAvailable()) {
            return primaryProvider;
        }
        AiImageProvider fallbackProvider = imageProviders.get(fallback);
        if (fallbackProvider != null && fallbackProvider.isAvailable()) {
            return fallbackProvider;
        }
        return imageProviders.get(AiProviderCode.STUB);
    }
}
