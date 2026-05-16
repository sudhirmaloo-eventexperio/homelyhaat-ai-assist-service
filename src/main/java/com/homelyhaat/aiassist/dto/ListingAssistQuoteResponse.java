package com.homelyhaat.aiassist.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ListingAssistQuoteResponse {

    private BigDecimal totalChargeInr = BigDecimal.ZERO;
    private BigDecimal availableCreditsInr = BigDecimal.ZERO;
    private boolean sufficientCredits;
    private boolean adminBypass;
    private List<ChargeLineItemDto> lineItems = new ArrayList<>();

    public BigDecimal getTotalChargeInr() {
        return totalChargeInr;
    }

    public void setTotalChargeInr(BigDecimal totalChargeInr) {
        this.totalChargeInr = totalChargeInr;
    }

    public BigDecimal getAvailableCreditsInr() {
        return availableCreditsInr;
    }

    public void setAvailableCreditsInr(BigDecimal availableCreditsInr) {
        this.availableCreditsInr = availableCreditsInr;
    }

    public boolean isSufficientCredits() {
        return sufficientCredits;
    }

    public void setSufficientCredits(boolean sufficientCredits) {
        this.sufficientCredits = sufficientCredits;
    }

    public boolean isAdminBypass() {
        return adminBypass;
    }

    public void setAdminBypass(boolean adminBypass) {
        this.adminBypass = adminBypass;
    }

    public List<ChargeLineItemDto> getLineItems() {
        return lineItems;
    }

    public void setLineItems(List<ChargeLineItemDto> lineItems) {
        this.lineItems = lineItems;
    }
}
