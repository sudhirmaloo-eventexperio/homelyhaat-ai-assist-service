package com.homelyhaat.aiassist.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.evxperio.common.dto.RequestHeader;
import com.evxperio.common.logging.CommonLogger;
import com.homelyhaat.aiassist.client.CoreCommerceClient;
import com.homelyhaat.aiassist.client.CoreCreditDebitRequest;
import com.homelyhaat.aiassist.client.CoreCreditDebitResponse;
import com.homelyhaat.aiassist.client.CoreMediaPersistClient;
import com.homelyhaat.aiassist.domain.AiArtifactType;
import com.homelyhaat.aiassist.domain.AiJobStatus;
import com.homelyhaat.aiassist.dto.GeneratedArtifactDto;
import com.homelyhaat.aiassist.dto.ListingAssistGenerateRequest;
import com.homelyhaat.aiassist.dto.ListingAssistGenerateResponse;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteRequest;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteResponse;
import com.homelyhaat.aiassist.entity.AiGenerationArtifact;
import com.homelyhaat.aiassist.entity.AiGenerationJob;
import com.homelyhaat.aiassist.exception.InsufficientCreditsException;
import com.homelyhaat.aiassist.provider.AiProviderRouter;
import com.homelyhaat.aiassist.provider.image.AiImageProvider;
import com.homelyhaat.aiassist.provider.image.ImageGenerationRequest;
import com.homelyhaat.aiassist.provider.image.ImageGenerationResult;
import com.homelyhaat.aiassist.provider.text.AiTextProvider;
import com.homelyhaat.aiassist.provider.text.TextGenerationRequest;
import com.homelyhaat.aiassist.provider.text.TextGenerationResult;
import com.homelyhaat.aiassist.repository.AiGenerationArtifactRepository;
import com.homelyhaat.aiassist.repository.AiGenerationJobRepository;
import com.homelyhaat.aiassist.util.UtcTime;
import com.homelyhaat.common.exception.BadDataException;

@Service
public class ListingAssistServiceImpl implements ListingAssistService {

    private static final CommonLogger logger = new CommonLogger(ListingAssistServiceImpl.class);

    private static final String JOB_TYPE_LISTING_ASSIST = "LISTING_ASSIST";
    private static final String CORE_DEBIT_ADMIN_BYPASS = "ADMIN_BYPASS";

    private final AiPricingService pricingService;
    private final CoreCommerceClient coreCommerceClient;
    private final AiGenerationJobRepository jobRepository;
    private final AiGenerationArtifactRepository artifactRepository;
    private final AiProviderRouter providerRouter;
    private final AdminPhoneAuthService adminPhoneAuthService;
    private final AiAssistAdminRateLimitService adminRateLimitService;
    private final CoreMediaPersistClient coreMediaPersistClient;

    public ListingAssistServiceImpl(AiPricingService pricingService,
                                    CoreCommerceClient coreCommerceClient,
                                    AiGenerationJobRepository jobRepository,
                                    AiGenerationArtifactRepository artifactRepository,
                                    AiProviderRouter providerRouter,
                                    AdminPhoneAuthService adminPhoneAuthService,
                                    AiAssistAdminRateLimitService adminRateLimitService,
                                    CoreMediaPersistClient coreMediaPersistClient) {
        this.pricingService = pricingService;
        this.coreCommerceClient = coreCommerceClient;
        this.jobRepository = jobRepository;
        this.artifactRepository = artifactRepository;
        this.providerRouter = providerRouter;
        this.adminPhoneAuthService = adminPhoneAuthService;
        this.adminRateLimitService = adminRateLimitService;
        this.coreMediaPersistClient = coreMediaPersistClient;
    }

    @Override
    public ListingAssistQuoteResponse quote(UUID sellerPersonId, RequestHeader requestHeader,
                                            ListingAssistQuoteRequest request) {
        boolean adminBypass = adminPhoneAuthService.isAdminCaller(requestHeader);
        ListingAssistQuoteResponse quote = pricingService.buildQuote(request);
        if (adminBypass) {
            quote.setAdminBypass(true);
            quote.setTotalChargeInr(BigDecimal.ZERO.setScale(2));
            quote.setAvailableCreditsInr(BigDecimal.ZERO);
            quote.setSufficientCredits(true);
            return quote;
        }
        BigDecimal available = coreCommerceClient.fetchAvailableCredits(sellerPersonId);
        quote.setAvailableCreditsInr(available);
        quote.setSufficientCredits(available.compareTo(quote.getTotalChargeInr()) >= 0);
        return quote;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ListingAssistGenerateResponse generate(UUID sellerPersonId, RequestHeader requestHeader,
                                                  ListingAssistGenerateRequest request) throws BadDataException {
        pricingService.validateImageCount(request.getImageCount());
        if (!request.isIncludeDescription() && !request.isIncludeAttributes() && request.getImageCount() == 0) {
            throw new BadDataException("At least one of description, attributes, or images must be requested");
        }

        boolean adminBypass = adminPhoneAuthService.isAdminCaller(requestHeader);
        if (adminBypass) {
            adminRateLimitService.checkAllowed(sellerPersonId, "GENERATE");
        }

        String idempotencyKey = resolveIdempotencyKey(request.getIdempotencyKey());
        var existing = jobRepository.findBySellerPersonIdAndIdempotencyKey(sellerPersonId, idempotencyKey);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        BigDecimal catalogCharge = pricingService.totalFromFlags(
                request.isIncludeDescription(), request.isIncludeAttributes(), request.getImageCount());
        BigDecimal billableCharge = adminBypass ? BigDecimal.ZERO.setScale(2) : catalogCharge;

        if (!adminBypass) {
            BigDecimal available = coreCommerceClient.fetchAvailableCredits(sellerPersonId);
            if (available.compareTo(billableCharge) < 0) {
                throw new InsufficientCreditsException(billableCharge, available);
            }
        }

        AiGenerationJob job = newJob(sellerPersonId, request, idempotencyKey, billableCharge, adminBypass);
        job.setStatus(AiJobStatus.RUNNING.name());
        job = jobRepository.save(job);

        try {
            if (adminBypass) {
                job.setCreditsDebitedInr(BigDecimal.ZERO.setScale(2));
                job.setCoreDebitReference(CORE_DEBIT_ADMIN_BYPASS);
                logger.info("Admin AI assist generate (no credit debit) - jobId: {}, personId: {}",
                        job.getJobId(), sellerPersonId);
            } else {
                CoreCreditDebitResponse debit = debitCredits(sellerPersonId, job, billableCharge, idempotencyKey);
                job.setCreditsDebitedInr(debit.getDebitedAmountInr());
                job.setCoreDebitReference(debit.getDebitReference());
            }

            List<AiGenerationArtifact> artifacts = new ArrayList<>();
            if (request.isIncludeDescription() || request.isIncludeAttributes()) {
                artifacts.addAll(generateTextArtifacts(job, request));
            }
            artifacts.addAll(generateImageArtifacts(job, request));
            artifactRepository.saveAll(artifacts);

            job.setStatus(AiJobStatus.COMPLETED.name());
            job.setCompletedAt(UtcTime.now());
            job = jobRepository.save(job);
            return toResponse(job);
        } catch (RuntimeException e) {
            job.setStatus(AiJobStatus.FAILED.name());
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(UtcTime.now());
            jobRepository.save(job);
            throw e;
        }
    }

    @Override
    public ListingAssistGenerateResponse getJob(UUID sellerPersonId, UUID jobId) throws BadDataException {
        AiGenerationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new BadDataException("AI generation job not found"));
        if (!sellerPersonId.equals(job.getSellerPersonId())) {
            throw new BadDataException("You are not allowed to access this job");
        }
        return toResponse(job);
    }

    private CoreCreditDebitResponse debitCredits(UUID sellerPersonId, AiGenerationJob job, BigDecimal totalCharge,
                                                 String idempotencyKey) {
        CoreCreditDebitRequest debitRequest = new CoreCreditDebitRequest();
        debitRequest.setJobId(job.getJobId());
        debitRequest.setIdempotencyKey(idempotencyKey);
        debitRequest.setAmountInr(totalCharge);
        debitRequest.setDescription("AI listing assist — job " + job.getJobId());
        return coreCommerceClient.debitCredits(sellerPersonId, debitRequest);
    }

    private List<AiGenerationArtifact> generateTextArtifacts(AiGenerationJob job, ListingAssistGenerateRequest request) {
        TextGenerationRequest textRequest = new TextGenerationRequest();
        textRequest.setJobId(job.getJobId());
        textRequest.setSellerPersonId(job.getSellerPersonId());
        textRequest.setListingId(job.getListingId());
        textRequest.setProductName(request.getProductName());
        textRequest.setProductHints(request.getProductHints());
        textRequest.setCategoryValueKey(request.getCategoryValueKey());
        textRequest.setSubcategoryValueKey(request.getSubcategoryValueKey());
        textRequest.setAttributeDefinitions(request.getAttributeDefinitions());

        AiTextProvider textProvider = providerRouter.resolveTextProvider();
        TextGenerationResult textResult = textProvider.generateListingAssist(textRequest);

        List<AiGenerationArtifact> artifacts = new ArrayList<>();
        if (request.isIncludeDescription()) {
            artifacts.add(textArtifact(job, textResult, AiArtifactType.DESCRIPTION.name(), 0,
                    textResult.getEnhancedDescription(), null));
        }
        if (request.isIncludeAttributes()) {
            artifacts.add(textArtifact(job, textResult, AiArtifactType.SUGGESTED_ATTRIBUTES.name(), 1,
                    null, new JSONArray(textResult.getSuggestedAttributeKeys()).toString()));
        }
        return artifacts;
    }

    private List<AiGenerationArtifact> generateImageArtifacts(AiGenerationJob job, ListingAssistGenerateRequest request) {
        if (request.getImageCount() <= 0) {
            return List.of();
        }
        AiImageProvider imageProvider = providerRouter.resolveImageProvider();
        List<AiGenerationArtifact> artifacts = new ArrayList<>();
        for (int i = 0; i < request.getImageCount(); i++) {
            ImageGenerationRequest imageRequest = new ImageGenerationRequest();
            imageRequest.setJobId(job.getJobId());
            imageRequest.setSellerPersonId(job.getSellerPersonId());
            imageRequest.setProductName(request.getProductName());
            imageRequest.setProductHints(request.getProductHints());
            imageRequest.setImageIndex(i + 1);
            ImageGenerationResult imageResult = imageProvider.generateProductImage(imageRequest);
            String providerUrl = imageResult.getImageUrl();
            String persistedUrl = providerUrl;
            CoreMediaPersistClient.CoreMediaPersistResponse persisted = coreMediaPersistClient.persistAiImage(
                    job.getSellerPersonId(),
                    providerUrl,
                    imageResult.getImageBase64(),
                    imageResult.getImageMimeType());
            if ((persistedUrl == null || persistedUrl.isBlank())
                    && imageResult.getImageBase64() != null && !imageResult.getImageBase64().isBlank()) {
                String mime = imageResult.getImageMimeType() != null ? imageResult.getImageMimeType() : "image/png";
                persistedUrl = "data:" + mime + ";base64," + imageResult.getImageBase64();
            }
            if (persisted != null && persisted.getMediaUrl() != null) {
                persistedUrl = persisted.getMediaUrl();
            }
            AiGenerationArtifact artifact = new AiGenerationArtifact();
            artifact.setJobId(job.getJobId());
            artifact.setArtifactType(AiArtifactType.IMAGE.name());
            artifact.setProviderCode(imageResult.getProviderCode().name());
            artifact.setModelName(imageResult.getModelName());
            artifact.setMediaUrl(persistedUrl);
            artifact.setMediaContentType("image/png");
            artifact.setSortOrder(10 + i);
            if (persisted != null && persisted.getMediaId() != null) {
                artifact.setContentJson("{\"mediaId\":\"" + persisted.getMediaId() + "\",\"providerUrl\":\""
                        + (providerUrl != null ? providerUrl : "") + "\"}");
            }
            artifacts.add(artifact);
        }
        return artifacts;
    }

    private AiGenerationArtifact textArtifact(AiGenerationJob job, TextGenerationResult textResult, String type,
                                              int sortOrder, String text, String json) {
        AiGenerationArtifact artifact = new AiGenerationArtifact();
        artifact.setJobId(job.getJobId());
        artifact.setArtifactType(type);
        artifact.setProviderCode(textResult.getProviderCode().name());
        artifact.setModelName(textResult.getModelName());
        artifact.setContentText(text);
        artifact.setContentJson(json);
        artifact.setSortOrder(sortOrder);
        return artifact;
    }

    private AiGenerationJob newJob(UUID sellerPersonId, ListingAssistGenerateRequest request, String idempotencyKey,
                                   BigDecimal totalCharge, boolean adminBypass) {
        AiGenerationJob job = new AiGenerationJob();
        job.setIdempotencyKey(idempotencyKey);
        job.setSellerPersonId(sellerPersonId);
        job.setListingId(request.getListingId());
        job.setListingInstanceId(request.getListingInstanceId());
        job.setVariantId(request.getVariantId());
        job.setCategoryValueKey(request.getCategoryValueKey());
        job.setSubcategoryValueKey(request.getSubcategoryValueKey());
        job.setJobType(JOB_TYPE_LISTING_ASSIST);
        job.setStatus(AiJobStatus.QUOTED.name());
        job.setRequestedImageCount(request.getImageCount());
        job.setIncludeDescription(request.isIncludeDescription());
        job.setIncludeAttributes(request.isIncludeAttributes());
        job.setProductName(request.getProductName());
        job.setProductHints(request.getProductHints());
        job.setPlatformChargeInr(totalCharge);
        job.setAdminBypass(adminBypass);
        return job;
    }

    private ListingAssistGenerateResponse toResponse(AiGenerationJob job) {
        ListingAssistGenerateResponse response = new ListingAssistGenerateResponse();
        response.setJobId(job.getJobId());
        response.setStatus(job.getStatus());
        response.setPlatformChargeInr(job.getPlatformChargeInr());
        response.setCreditsDebitedInr(job.getCreditsDebitedInr());
        response.setAdminBypass(job.isAdminBypass());

        List<AiGenerationArtifact> artifacts = artifactRepository.findByJobIdOrderBySortOrderAsc(job.getJobId());
        for (AiGenerationArtifact artifact : artifacts) {
            if (AiArtifactType.DESCRIPTION.name().equals(artifact.getArtifactType())) {
                response.setEnhancedDescription(artifact.getContentText());
            }
            if (AiArtifactType.SUGGESTED_ATTRIBUTES.name().equals(artifact.getArtifactType())
                    && artifact.getContentJson() != null) {
                JSONArray keys = new JSONArray(artifact.getContentJson());
                for (int i = 0; i < keys.length(); i++) {
                    response.getSuggestedAttributeKeys().add(keys.getString(i));
                }
            }
            response.getArtifacts().add(toArtifactDto(artifact));
        }
        return response;
    }

    private GeneratedArtifactDto toArtifactDto(AiGenerationArtifact artifact) {
        GeneratedArtifactDto dto = new GeneratedArtifactDto();
        dto.setArtifactId(artifact.getArtifactId());
        dto.setArtifactType(artifact.getArtifactType());
        dto.setProviderCode(artifact.getProviderCode());
        dto.setModelName(artifact.getModelName());
        dto.setContentText(artifact.getContentText());
        dto.setMediaUrl(artifact.getMediaUrl());
        dto.setMediaContentType(artifact.getMediaContentType());
        dto.setSortOrder(artifact.getSortOrder());
        if (artifact.getContentJson() != null && artifact.getContentJson().contains("providerUrl")) {
            try {
                org.json.JSONObject meta = new org.json.JSONObject(artifact.getContentJson());
                dto.setProviderMediaUrl(meta.optString("providerUrl", null));
                if (meta.has("mediaId") && !meta.isNull("mediaId")) {
                    dto.setMediaId(UUID.fromString(meta.getString("mediaId")));
                }
            } catch (Exception ignored) {
                // legacy artifact json
            }
        }
        if (AiArtifactType.SUGGESTED_ATTRIBUTES.name().equals(artifact.getArtifactType())
                && artifact.getContentJson() != null && artifact.getContentJson().startsWith("[")) {
            JSONArray keys = new JSONArray(artifact.getContentJson());
            List<String> suggested = new ArrayList<>();
            for (int i = 0; i < keys.length(); i++) {
                suggested.add(keys.getString(i));
            }
            dto.setSuggestedAttributeKeys(suggested);
        }
        return dto;
    }

    private String resolveIdempotencyKey(String provided) {
        if (StringUtils.isNotBlank(provided)) {
            return provided.trim();
        }
        return UUID.randomUUID().toString();
    }
}
