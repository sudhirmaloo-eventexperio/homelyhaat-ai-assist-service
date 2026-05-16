package com.homelyhaat.aiassist.provider.text;

import java.util.ArrayList;
import java.util.List;

import com.homelyhaat.aiassist.domain.AiProviderCode;

public class TextGenerationResult {

    private AiProviderCode providerCode;
    private String modelName;
    private String enhancedDescription;
    private List<String> suggestedAttributeKeys = new ArrayList<>();
    private Integer promptTokens;
    private Integer completionTokens;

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

    public String getEnhancedDescription() {
        return enhancedDescription;
    }

    public void setEnhancedDescription(String enhancedDescription) {
        this.enhancedDescription = enhancedDescription;
    }

    public List<String> getSuggestedAttributeKeys() {
        return suggestedAttributeKeys;
    }

    public void setSuggestedAttributeKeys(List<String> suggestedAttributeKeys) {
        this.suggestedAttributeKeys = suggestedAttributeKeys;
    }

    public Integer getPromptTokens() {
        return promptTokens;
    }

    public void setPromptTokens(Integer promptTokens) {
        this.promptTokens = promptTokens;
    }

    public Integer getCompletionTokens() {
        return completionTokens;
    }

    public void setCompletionTokens(Integer completionTokens) {
        this.completionTokens = completionTokens;
    }
}
