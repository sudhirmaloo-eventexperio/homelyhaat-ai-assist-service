package com.homelyhaat.aiassist.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.homelyhaat.aiassist.config.AiAssistProperties;
import com.homelyhaat.aiassist.config.AiPricingProperties;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteRequest;

class AiPricingServiceTest {

    private AiPricingService pricingService;

    @BeforeEach
    void setUp() {
        AiPricingProperties pricing = new AiPricingProperties();
        pricing.setDescriptionInr(new BigDecimal("5.00"));
        pricing.setAttributesInr(new BigDecimal("3.00"));
        pricing.setImageInr(new BigDecimal("15.00"));
        AiAssistProperties assist = new AiAssistProperties();
        assist.setMaxImagesPerRequest(3);
        pricingService = new AiPricingService(pricing, assist);
    }

    @Test
    void quoteTotalsDescriptionAttributesAndImages() {
        ListingAssistQuoteRequest request = new ListingAssistQuoteRequest();
        request.setProductName("Masala Dosa");
        request.setIncludeDescription(true);
        request.setIncludeAttributes(true);
        request.setImageCount(2);

        var quote = pricingService.buildQuote(request);
        assertThat(quote.getTotalChargeInr()).isEqualByComparingTo("38.00");
        assertThat(quote.getLineItems()).hasSize(3);
    }
}
