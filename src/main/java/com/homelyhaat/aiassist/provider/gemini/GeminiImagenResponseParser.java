package com.homelyhaat.aiassist.provider.gemini;

import org.json.JSONArray;
import org.json.JSONObject;

import com.homelyhaat.aiassist.domain.AiProviderCode;
import com.homelyhaat.aiassist.exception.AiProviderException;
import com.homelyhaat.aiassist.provider.image.ImageGenerationResult;

final class GeminiImagenResponseParser {

    private GeminiImagenResponseParser() {
    }

    static ImageGenerationResult parse(String responseBody, String modelName) {
        JSONObject root = new JSONObject(responseBody);
        JSONArray predictions = root.optJSONArray("predictions");
        if (predictions != null && !predictions.isEmpty()) {
            return fromPrediction(predictions.getJSONObject(0), modelName);
        }
        JSONArray generated = root.optJSONArray("generatedImages");
        if (generated != null && !generated.isEmpty()) {
            return fromGeneratedImagesEntry(generated.getJSONObject(0), modelName);
        }
        throw new AiProviderException("Gemini image response contained no predictions");
    }

    private static ImageGenerationResult fromPrediction(JSONObject prediction, String modelName) {
        String base64 = prediction.optString("bytesBase64Encoded", null);
        if (base64 == null || base64.isBlank()) {
            throw new AiProviderException("Gemini image response missing bytesBase64Encoded");
        }
        ImageGenerationResult result = new ImageGenerationResult();
        result.setProviderCode(AiProviderCode.GEMINI);
        result.setModelName(modelName);
        result.setImageMimeType(prediction.optString("mimeType", "image/png"));
        result.setImageBase64(base64);
        return result;
    }

    private static ImageGenerationResult fromGeneratedImagesEntry(JSONObject entry, String modelName) {
        JSONObject image = entry.optJSONObject("image");
        if (image == null) {
            throw new AiProviderException("Gemini image response missing image object");
        }
        String base64 = image.optString("imageBytes", image.optString("bytesBase64Encoded", null));
        if (base64 == null || base64.isBlank()) {
            throw new AiProviderException("Gemini image response missing image bytes");
        }
        ImageGenerationResult result = new ImageGenerationResult();
        result.setProviderCode(AiProviderCode.GEMINI);
        result.setModelName(modelName);
        result.setImageMimeType(image.optString("mimeType", "image/png"));
        result.setImageBase64(base64);
        return result;
    }
}
