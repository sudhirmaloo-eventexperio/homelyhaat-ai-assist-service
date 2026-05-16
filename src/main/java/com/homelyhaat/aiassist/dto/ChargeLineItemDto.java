package com.homelyhaat.aiassist.dto;

import java.math.BigDecimal;

public class ChargeLineItemDto {

    private String code;
    private String label;
    private int quantity;
    private BigDecimal unitPriceInr;
    private BigDecimal lineTotalInr;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPriceInr() {
        return unitPriceInr;
    }

    public void setUnitPriceInr(BigDecimal unitPriceInr) {
        this.unitPriceInr = unitPriceInr;
    }

    public BigDecimal getLineTotalInr() {
        return lineTotalInr;
    }

    public void setLineTotalInr(BigDecimal lineTotalInr) {
        this.lineTotalInr = lineTotalInr;
    }
}
