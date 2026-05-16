package com.homelyhaat.aiassist.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai-assist.pricing")
public class AiPricingProperties {

    private BigDecimal descriptionInr = new BigDecimal("5.00");
    private BigDecimal attributesInr = new BigDecimal("3.00");
    private BigDecimal imageInr = new BigDecimal("15.00");

    public BigDecimal getDescriptionInr() {
        return descriptionInr;
    }

    public void setDescriptionInr(BigDecimal descriptionInr) {
        this.descriptionInr = descriptionInr;
    }

    public BigDecimal getAttributesInr() {
        return attributesInr;
    }

    public void setAttributesInr(BigDecimal attributesInr) {
        this.attributesInr = attributesInr;
    }

    public BigDecimal getImageInr() {
        return imageInr;
    }

    public void setImageInr(BigDecimal imageInr) {
        this.imageInr = imageInr;
    }
}
