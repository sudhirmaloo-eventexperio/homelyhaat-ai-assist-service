package com.homelyhaat.aiassist.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.homelyhaat.aiassist.config.AiAssistProperties;
import com.homelyhaat.aiassist.config.AiPricingProperties;
import com.homelyhaat.aiassist.dto.ChargeLineItemDto;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteRequest;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteResponse;

@Service
public class AiPricingService {

    public static final String CODE_DESCRIPTION = "AI_DESCRIPTION";
    public static final String CODE_ATTRIBUTES = "AI_ATTRIBUTES";
    public static final String CODE_IMAGE = "AI_IMAGE";

    private final AiPricingProperties pricingProperties;
    private final AiAssistProperties aiAssistProperties;

    public AiPricingService(AiPricingProperties pricingProperties, AiAssistProperties aiAssistProperties) {
        this.pricingProperties = pricingProperties;
        this.aiAssistProperties = aiAssistProperties;
    }

    public void validateImageCount(int imageCount) {
        if (imageCount < 0 || imageCount > aiAssistProperties.getMaxImagesPerRequest()) {
            throw new IllegalArgumentException(
                    "imageCount must be between 0 and " + aiAssistProperties.getMaxImagesPerRequest());
        }
    }

    public ListingAssistQuoteResponse buildQuote(ListingAssistQuoteRequest request) {
        validateImageCount(request.getImageCount());
        ListingAssistQuoteResponse response = new ListingAssistQuoteResponse();
        response.setLineItems(buildLineItems(request.isIncludeDescription(), request.isIncludeAttributes(),
                request.getImageCount()));
        response.setTotalChargeInr(sumLineItems(response.getLineItems()));
        return response;
    }

    public List<ChargeLineItemDto> buildLineItems(boolean includeDescription, boolean includeAttributes, int imageCount) {
        List<ChargeLineItemDto> items = new ArrayList<>();
        if (includeDescription) {
            items.add(lineItem(CODE_DESCRIPTION, "AI description generation", 1, pricingProperties.getDescriptionInr()));
        }
        if (includeAttributes) {
            items.add(lineItem(CODE_ATTRIBUTES, "AI attribute suggestions", 1, pricingProperties.getAttributesInr()));
        }
        if (imageCount > 0) {
            items.add(lineItem(CODE_IMAGE, "AI product image", imageCount, pricingProperties.getImageInr()));
        }
        return items;
    }

    public BigDecimal totalFromFlags(boolean includeDescription, boolean includeAttributes, int imageCount) {
        return sumLineItems(buildLineItems(includeDescription, includeAttributes, imageCount));
    }

    private ChargeLineItemDto lineItem(String code, String label, int quantity, BigDecimal unitPrice) {
        ChargeLineItemDto item = new ChargeLineItemDto();
        item.setCode(code);
        item.setLabel(label);
        item.setQuantity(quantity);
        BigDecimal unit = unitPrice.setScale(2, RoundingMode.HALF_UP);
        item.setUnitPriceInr(unit);
        item.setLineTotalInr(unit.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP));
        return item;
    }

    private BigDecimal sumLineItems(List<ChargeLineItemDto> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (ChargeLineItemDto item : items) {
            total = total.add(item.getLineTotalInr());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
