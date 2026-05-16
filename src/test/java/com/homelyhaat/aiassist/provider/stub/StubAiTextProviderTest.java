package com.homelyhaat.aiassist.provider.stub;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.homelyhaat.aiassist.dto.AttributeDefinitionSnapshotDto;
import com.homelyhaat.aiassist.provider.text.TextGenerationRequest;

class StubAiTextProviderTest {

    private final StubAiTextProvider provider = new StubAiTextProvider();

    @Test
    void generatesDescriptionAndAttributeKeys() {
        TextGenerationRequest request = new TextGenerationRequest();
        request.setJobId(UUID.randomUUID());
        request.setSellerPersonId(UUID.randomUUID());
        request.setProductName("Ghee Roast");
        request.setProductHints("crispy, homestyle");
        AttributeDefinitionSnapshotDto attr = new AttributeDefinitionSnapshotDto();
        attr.setAttributeKey("SPICE_LEVEL");
        attr.setRequired(true);
        request.setAttributeDefinitions(List.of(attr));

        var result = provider.generateListingAssist(request);
        assertThat(result.getEnhancedDescription()).contains("Ghee Roast");
        assertThat(result.getSuggestedAttributeKeys()).contains("SPICE_LEVEL");
    }
}
