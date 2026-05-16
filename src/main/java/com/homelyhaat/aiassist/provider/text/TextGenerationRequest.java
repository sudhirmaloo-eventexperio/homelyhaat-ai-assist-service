package com.homelyhaat.aiassist.provider.text;

import java.util.List;
import java.util.UUID;

import com.homelyhaat.aiassist.dto.AttributeDefinitionSnapshotDto;

public class TextGenerationRequest {

    private UUID jobId;
    private UUID sellerPersonId;
    private UUID listingId;
    private String productName;
    private String productHints;
    private String categoryValueKey;
    private String subcategoryValueKey;
    private List<AttributeDefinitionSnapshotDto> attributeDefinitions;

    public UUID getJobId() {
        return jobId;
    }

    public void setJobId(UUID jobId) {
        this.jobId = jobId;
    }

    public UUID getSellerPersonId() {
        return sellerPersonId;
    }

    public void setSellerPersonId(UUID sellerPersonId) {
        this.sellerPersonId = sellerPersonId;
    }

    public UUID getListingId() {
        return listingId;
    }

    public void setListingId(UUID listingId) {
        this.listingId = listingId;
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

    public List<AttributeDefinitionSnapshotDto> getAttributeDefinitions() {
        return attributeDefinitions;
    }

    public void setAttributeDefinitions(List<AttributeDefinitionSnapshotDto> attributeDefinitions) {
        this.attributeDefinitions = attributeDefinitions;
    }
}
