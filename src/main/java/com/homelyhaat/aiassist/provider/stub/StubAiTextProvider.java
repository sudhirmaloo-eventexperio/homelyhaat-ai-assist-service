package com.homelyhaat.aiassist.provider.stub;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.homelyhaat.aiassist.domain.AiProviderCode;
import com.homelyhaat.aiassist.dto.AttributeDefinitionSnapshotDto;
import com.homelyhaat.aiassist.provider.text.AiTextProvider;
import com.homelyhaat.aiassist.provider.text.TextGenerationRequest;
import com.homelyhaat.aiassist.provider.text.TextGenerationResult;

@Component
public class StubAiTextProvider implements AiTextProvider {

    @Override
    public AiProviderCode providerCode() {
        return AiProviderCode.STUB;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public TextGenerationResult generateListingAssist(TextGenerationRequest request) {
        TextGenerationResult result = new TextGenerationResult();
        result.setProviderCode(AiProviderCode.STUB);
        result.setModelName("stub-text-v1");
        String hints = request.getProductHints() == null ? "" : " " + request.getProductHints();
        result.setEnhancedDescription("Premium homemade " + request.getProductName() + hints
                + ". Crafted with care for a fresh, authentic taste. Ideal for everyday enjoyment.");
        result.setSuggestedAttributeKeys(suggestKeys(request.getAttributeDefinitions()));
        result.setPromptTokens(120);
        result.setCompletionTokens(80);
        return result;
    }

    private List<String> suggestKeys(List<AttributeDefinitionSnapshotDto> definitions) {
        if (definitions == null || definitions.isEmpty()) {
            return List.of();
        }
        List<String> keys = new ArrayList<>();
        for (AttributeDefinitionSnapshotDto def : definitions) {
            if (Boolean.TRUE.equals(def.getRequired()) && keys.size() < 5) {
                keys.add(def.getAttributeKey());
            }
        }
        if (keys.isEmpty()) {
            return definitions.stream()
                    .limit(5)
                    .map(AttributeDefinitionSnapshotDto::getAttributeKey)
                    .collect(Collectors.toList());
        }
        return keys;
    }
}
