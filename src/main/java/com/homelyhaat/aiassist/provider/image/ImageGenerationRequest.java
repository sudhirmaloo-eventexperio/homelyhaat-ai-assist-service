package com.homelyhaat.aiassist.provider.image;

import java.util.UUID;

public class ImageGenerationRequest {

    private UUID jobId;
    private UUID sellerPersonId;
    private String productName;
    private String productHints;
    private int imageIndex;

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

    public int getImageIndex() {
        return imageIndex;
    }

    public void setImageIndex(int imageIndex) {
        this.imageIndex = imageIndex;
    }
}
