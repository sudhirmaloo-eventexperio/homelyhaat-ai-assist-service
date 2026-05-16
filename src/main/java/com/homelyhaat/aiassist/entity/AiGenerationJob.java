package com.homelyhaat.aiassist.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import com.homelyhaat.aiassist.util.UtcTime;

@Entity
@Table(name = "ai_generation_job", schema = "ai_assist")
public class AiGenerationJob {

    @Id
    @Column(name = "job_id")
    private UUID jobId;

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Column(name = "seller_person_id", nullable = false)
    private UUID sellerPersonId;

    @Column(name = "listing_id")
    private UUID listingId;

    @Column(name = "listing_instance_id")
    private UUID listingInstanceId;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "category_value_key", length = 150)
    private String categoryValueKey;

    @Column(name = "subcategory_value_key", length = 150)
    private String subcategoryValueKey;

    @Column(name = "job_type", nullable = false, length = 32)
    private String jobType;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "requested_image_count", nullable = false)
    private int requestedImageCount;

    @Column(name = "include_description", nullable = false)
    private boolean includeDescription = true;

    @Column(name = "include_attributes", nullable = false)
    private boolean includeAttributes = true;

    @Column(name = "product_name", length = 500)
    private String productName;

    @Column(name = "product_hints")
    private String productHints;

    @Column(name = "platform_charge_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal platformChargeInr = BigDecimal.ZERO;

    @Column(name = "credits_debited_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal creditsDebitedInr = BigDecimal.ZERO;

    @Column(name = "core_debit_reference", length = 128)
    private String coreDebitReference;

    @Column(name = "admin_bypass", nullable = false)
    private boolean adminBypass;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @PrePersist
    void onCreate() {
        if (jobId == null) {
            jobId = UUID.randomUUID();
        }
        OffsetDateTime now = UtcTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = UtcTime.now();
    }

    public UUID getJobId() {
        return jobId;
    }

    public void setJobId(UUID jobId) {
        this.jobId = jobId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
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

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getRequestedImageCount() {
        return requestedImageCount;
    }

    public void setRequestedImageCount(int requestedImageCount) {
        this.requestedImageCount = requestedImageCount;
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

    public BigDecimal getPlatformChargeInr() {
        return platformChargeInr;
    }

    public void setPlatformChargeInr(BigDecimal platformChargeInr) {
        this.platformChargeInr = platformChargeInr;
    }

    public BigDecimal getCreditsDebitedInr() {
        return creditsDebitedInr;
    }

    public void setCreditsDebitedInr(BigDecimal creditsDebitedInr) {
        this.creditsDebitedInr = creditsDebitedInr;
    }

    public String getCoreDebitReference() {
        return coreDebitReference;
    }

    public void setCoreDebitReference(String coreDebitReference) {
        this.coreDebitReference = coreDebitReference;
    }

    public boolean isAdminBypass() {
        return adminBypass;
    }

    public void setAdminBypass(boolean adminBypass) {
        this.adminBypass = adminBypass;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public OffsetDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(OffsetDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
