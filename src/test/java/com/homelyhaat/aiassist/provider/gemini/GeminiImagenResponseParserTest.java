package com.homelyhaat.aiassist.provider.gemini;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.homelyhaat.aiassist.domain.AiProviderCode;
import com.homelyhaat.aiassist.provider.image.ImageGenerationResult;

class GeminiImagenResponseParserTest {

    @Test
    void parsesPredictEndpointResponse() {
        String json = """
                {"predictions":[{"bytesBase64Encoded":"aGVsbG8=","mimeType":"image/png"}]}
                """;
        ImageGenerationResult result = GeminiImagenResponseParser.parse(json, "imagen-3.0-generate-002");
        assertEquals(AiProviderCode.GEMINI, result.getProviderCode());
        assertEquals("imagen-3.0-generate-002", result.getModelName());
        assertEquals("aGVsbG8=", result.getImageBase64());
        assertEquals("image/png", result.getImageMimeType());
        assertNotNull(result.getImageBase64());
    }
}
