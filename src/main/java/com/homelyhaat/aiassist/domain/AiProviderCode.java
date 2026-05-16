package com.homelyhaat.aiassist.domain;

public enum AiProviderCode {
    OPENAI,
    GEMINI,
    STUB;

    public static AiProviderCode fromConfig(String value) {
        if (value == null || value.isBlank()) {
            return STUB;
        }
        return switch (value.trim().toLowerCase()) {
            case "openai" -> OPENAI;
            case "gemini" -> GEMINI;
            case "stub" -> STUB;
            default -> AiProviderCode.valueOf(value.trim().toUpperCase());
        };
    }
}
