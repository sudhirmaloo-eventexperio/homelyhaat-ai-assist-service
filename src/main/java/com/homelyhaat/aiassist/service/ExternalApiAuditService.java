package com.homelyhaat.aiassist.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.homelyhaat.aiassist.domain.AiOperation;
import com.homelyhaat.aiassist.domain.AiProviderCode;
import com.homelyhaat.aiassist.entity.ExternalApiAudit;
import com.homelyhaat.aiassist.repository.ExternalApiAuditRepository;
import com.homelyhaat.aiassist.util.AuditHashUtil;

@Service
public class ExternalApiAuditService {

    private final ExternalApiAuditRepository auditRepository;

    public ExternalApiAuditService(ExternalApiAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSuccess(AuditContext ctx) {
        ExternalApiAudit audit = base(ctx);
        audit.setSuccess(true);
        audit.setResponseStatusCode(ctx.responseStatusCode());
        audit.setResponsePayloadHash(AuditHashUtil.sha256Hex(ctx.responsePayload()));
        audit.setLatencyMs(ctx.latencyMs());
        audit.setPromptTokens(ctx.promptTokens());
        audit.setCompletionTokens(ctx.completionTokens());
        audit.setEstimatedCostUsd(ctx.estimatedCostUsd());
        auditRepository.save(audit);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(AuditContext ctx, String errorMessage) {
        ExternalApiAudit audit = base(ctx);
        audit.setSuccess(false);
        audit.setErrorMessage(errorMessage);
        audit.setResponseStatusCode(ctx.responseStatusCode());
        audit.setLatencyMs(ctx.latencyMs());
        auditRepository.save(audit);
    }

    private ExternalApiAudit base(AuditContext ctx) {
        ExternalApiAudit audit = new ExternalApiAudit();
        audit.setJobId(ctx.jobId());
        audit.setSellerPersonId(ctx.sellerPersonId());
        audit.setListingId(ctx.listingId());
        audit.setProviderCode(ctx.providerCode().name());
        audit.setOperation(ctx.operation().name());
        audit.setHttpMethod(ctx.httpMethod());
        audit.setRequestUrl(ctx.requestUrl());
        audit.setModelName(ctx.modelName());
        audit.setRequestPayloadHash(AuditHashUtil.sha256Hex(ctx.requestPayload()));
        return audit;
    }

    public record AuditContext(
            UUID jobId,
            UUID sellerPersonId,
            UUID listingId,
            AiProviderCode providerCode,
            AiOperation operation,
            String httpMethod,
            String requestUrl,
            String modelName,
            String requestPayload,
            String responsePayload,
            Integer responseStatusCode,
            Integer latencyMs,
            Integer promptTokens,
            Integer completionTokens,
            BigDecimal estimatedCostUsd) {
    }
}
