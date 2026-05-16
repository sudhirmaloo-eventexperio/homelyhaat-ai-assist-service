package com.homelyhaat.aiassist.client;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CoreCreditDebitResponse {

    private String debitReference;
    private UUID paymentOrderId;
    private BigDecimal debitedAmountInr;
    private BigDecimal remainingBalanceInr;
    private boolean idempotentReplay;

    public String getDebitReference() {
        return debitReference;
    }

    public void setDebitReference(String debitReference) {
        this.debitReference = debitReference;
    }

    public UUID getPaymentOrderId() {
        return paymentOrderId;
    }

    public void setPaymentOrderId(UUID paymentOrderId) {
        this.paymentOrderId = paymentOrderId;
    }

    public BigDecimal getDebitedAmountInr() {
        return debitedAmountInr;
    }

    public void setDebitedAmountInr(BigDecimal debitedAmountInr) {
        this.debitedAmountInr = debitedAmountInr;
    }

    public BigDecimal getRemainingBalanceInr() {
        return remainingBalanceInr;
    }

    public void setRemainingBalanceInr(BigDecimal remainingBalanceInr) {
        this.remainingBalanceInr = remainingBalanceInr;
    }

    public boolean isIdempotentReplay() {
        return idempotentReplay;
    }

    public void setIdempotentReplay(boolean idempotentReplay) {
        this.idempotentReplay = idempotentReplay;
    }
}
