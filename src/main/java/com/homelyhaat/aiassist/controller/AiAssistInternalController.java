package com.homelyhaat.aiassist.controller;

import static com.homelyhaat.common.dto.APIResponse.APIResponseConstant.API_STATUS_SUCCESS;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.homelyhaat.aiassist.dto.ListingAssistGenerateResponse;
import com.homelyhaat.aiassist.entity.ExternalApiAudit;
import com.homelyhaat.aiassist.repository.ExternalApiAuditRepository;
import com.homelyhaat.aiassist.service.ListingAssistService;
import com.homelyhaat.common.dto.APIResponse;
import com.homelyhaat.common.exception.BadDataException;

@RestController
@RequestMapping("/internal")
public class AiAssistInternalController {

    private final ListingAssistService listingAssistService;
    private final ExternalApiAuditRepository auditRepository;

    public AiAssistInternalController(ListingAssistService listingAssistService,
                                      ExternalApiAuditRepository auditRepository) {
        this.listingAssistService = listingAssistService;
        this.auditRepository = auditRepository;
    }

    @GetMapping("/jobs/{jobId}/sellers/{sellerPersonId}")
    public ResponseEntity<APIResponse<ListingAssistGenerateResponse>> getJobInternal(
            @PathVariable UUID jobId,
            @PathVariable UUID sellerPersonId) throws BadDataException {
        return ResponseEntity.ok(new APIResponse<>(API_STATUS_SUCCESS, "Job fetched",
                listingAssistService.getJob(sellerPersonId, jobId)));
    }

    @GetMapping("/jobs/{jobId}/audit")
    public ResponseEntity<APIResponse<List<AuditSummary>>> listAudit(@PathVariable UUID jobId) {
        List<AuditSummary> rows = auditRepository.findByJobIdOrderByCreatedAtAsc(jobId).stream()
                .map(AuditSummary::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new APIResponse<>(API_STATUS_SUCCESS, "Audit rows fetched", rows));
    }

    public record AuditSummary(
            UUID auditId,
            String providerCode,
            String operation,
            boolean success,
            Integer latencyMs,
            String modelName) {

        static AuditSummary from(ExternalApiAudit audit) {
            return new AuditSummary(
                    audit.getAuditId(),
                    audit.getProviderCode(),
                    audit.getOperation(),
                    audit.isSuccess(),
                    audit.getLatencyMs(),
                    audit.getModelName());
        }
    }
}
