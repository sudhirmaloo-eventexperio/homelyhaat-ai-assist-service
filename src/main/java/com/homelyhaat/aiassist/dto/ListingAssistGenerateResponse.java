package com.homelyhaat.aiassist.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ListingAssistGenerateResponse {

    private UUID jobId;
    private String status;
    private BigDecimal platformChargeInr;
    private BigDecimal creditsDebitedInr;
    private boolean adminBypass;
    private String enhancedDescription;
    private List<String> suggestedAttributeKeys = new ArrayList<>();
    private List<GeneratedArtifactDto> artifacts = new ArrayList<>();

    public UUID getJobId() {
        return jobId;
    }

    public void setJobId(UUID jobId) {
        this.jobId = jobId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public boolean isAdminBypass() {
        return adminBypass;
    }

    public void setAdminBypass(boolean adminBypass) {
        this.adminBypass = adminBypass;
    }

    public String getEnhancedDescription() {
        return enhancedDescription;
    }

    public void setEnhancedDescription(String enhancedDescription) {
        this.enhancedDescription = enhancedDescription;
    }

    public List<String> getSuggestedAttributeKeys() {
        return suggestedAttributeKeys;
    }

    public void setSuggestedAttributeKeys(List<String> suggestedAttributeKeys) {
        this.suggestedAttributeKeys = suggestedAttributeKeys;
    }

    public List<GeneratedArtifactDto> getArtifacts() {
        return artifacts;
    }

    public void setArtifacts(List<GeneratedArtifactDto> artifacts) {
        this.artifacts = artifacts;
    }
}
