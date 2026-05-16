package com.homelyhaat.aiassist.client;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CoreCreditBalanceResponse {

    private BigDecimal availableBalanceInr;

    public BigDecimal getAvailableBalanceInr() {
        return availableBalanceInr;
    }

    public void setAvailableBalanceInr(BigDecimal availableBalanceInr) {
        this.availableBalanceInr = availableBalanceInr;
    }
}
