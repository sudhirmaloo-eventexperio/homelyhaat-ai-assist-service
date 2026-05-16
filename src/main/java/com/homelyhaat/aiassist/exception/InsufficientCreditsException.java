package com.homelyhaat.aiassist.exception;

import java.math.BigDecimal;

public class InsufficientCreditsException extends RuntimeException {

    private final BigDecimal requiredInr;
    private final BigDecimal availableInr;

    public InsufficientCreditsException(BigDecimal requiredInr, BigDecimal availableInr) {
        super("Insufficient Creator Credit balance. Required: ₹" + requiredInr + ", available: ₹" + availableInr);
        this.requiredInr = requiredInr;
        this.availableInr = availableInr;
    }

    public BigDecimal getRequiredInr() {
        return requiredInr;
    }

    public BigDecimal getAvailableInr() {
        return availableInr;
    }
}
