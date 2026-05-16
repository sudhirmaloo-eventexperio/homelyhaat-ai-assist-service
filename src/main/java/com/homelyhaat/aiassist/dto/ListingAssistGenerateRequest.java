package com.homelyhaat.aiassist.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ListingAssistGenerateRequest {

    @Size(max = 128)
    private String idempotencyKey;

    private UUID listingId;
    private UUID listingInstanceId;
    private UUID variantId;

    @Size(max = 150)
    private String categoryValueKey;

    @Size(max = 150)
    private String subcategoryValueKey;

    @NotBlank
    @Size(max = 500)
    private String productName;

    @Size(max = 4000)
    private String productHints;

    private boolean includeDescription = true;
    private boolean includeAttributes = true;

    @Min(0)
    @Max(3)
    private int imageCount;

    private List<AttributeDefinitionSnapshotDto> attributeDefinitions;

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public UUID getListingId() {
        return listingId;
    }

    public void setListingId(UUID listingId) {
        this.listingId = listingId;
    }

    public UUID getListingInstanceId() {
        return listingInstanceId;
    }

    public void setListingInstanceId(UUID listingInstanceId) {
        this.listingInstanceId = listingInstanceId;
    }

    public UUID getVariantId() {
        return variantId;
    }

    public void setVariantId(UUID variantId) {
        this.variantId = variantId;
    }

    public String getCategoryValueKey() {
        return categoryValueKey;
    }

    public void setCategoryValueKey(String categoryValueKey) {
        this.categoryValueKey = categoryValueKey;
    }

    public String getSubcategoryValueKey() {
        return subcategoryValueKey;
    }

    public void setSubcategoryValueKey(String subcategoryValueKey) {
        this.subcategoryValueKey = subcategoryValueKey;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductHints() {
        return productHints;
    }

    public void setProductHints(String productHints) {
        this.productHints = productHints;
    }

    public boolean isIncludeDescription() {
        return includeDescription;
    }

    public void setIncludeDescription(boolean includeDescription) {
        this.includeDescription = includeDescription;
    }

    public boolean isIncludeAttributes() {
        return includeAttributes;
    }

    public void setIncludeAttributes(boolean includeAttributes) {
        this.includeAttributes = includeAttributes;
    }

    public int getImageCount() {
        return imageCount;
    }

    public void setImageCount(int imageCount) {
        this.imageCount = imageCount;
    }

    public List<AttributeDefinitionSnapshotDto> getAttributeDefinitions() {
        return attributeDefinitions;
    }

    public void setAttributeDefinitions(List<AttributeDefinitionSnapshotDto> attributeDefinitions) {
        this.attributeDefinitions = attributeDefinitions;
    }
}
