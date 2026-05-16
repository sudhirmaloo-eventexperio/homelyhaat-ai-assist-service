package com.homelyhaat.aiassist.controller;

import static com.homelyhaat.common.dto.APIResponse.APIResponseConstant.API_STATUS_SUCCESS;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.evxperio.common.dto.RequestHeader;
import com.homelyhaat.aiassist.dto.ListingAssistGenerateRequest;
import com.homelyhaat.aiassist.dto.ListingAssistGenerateResponse;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteRequest;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteResponse;
import com.homelyhaat.aiassist.service.ListingAssistService;
import com.homelyhaat.aiassist.util.AiAssistAccessHelper;
import com.homelyhaat.common.dto.APIResponse;
import com.homelyhaat.common.exception.BadDataException;

@RestController
@RequestMapping("/listing-assist")
@Validated
public class ListingAssistController {

    private final ListingAssistService listingAssistService;
    private final AiAssistAccessHelper accessHelper;

    public ListingAssistController(ListingAssistService listingAssistService, AiAssistAccessHelper accessHelper) {
        this.listingAssistService = listingAssistService;
        this.accessHelper = accessHelper;
    }

    @PostMapping("/quote")
    public ResponseEntity<APIResponse<ListingAssistQuoteResponse>> quote(
            RequestHeader requestHeader,
            @Validated @RequestBody ListingAssistQuoteRequest request) throws BadDataException {
        UUID sellerPersonId = accessHelper.requireSellerPersonId(requestHeader);
        return ResponseEntity.ok(new APIResponse<>(API_STATUS_SUCCESS, "Quote calculated",
                listingAssistService.quote(sellerPersonId, requestHeader, request)));
    }

    @PostMapping("/generate")
    public ResponseEntity<APIResponse<ListingAssistGenerateResponse>> generate(
            RequestHeader requestHeader,
            @Validated @RequestBody ListingAssistGenerateRequest request) throws BadDataException {
        UUID sellerPersonId = accessHelper.requireSellerPersonId(requestHeader);
        return ResponseEntity.ok(new APIResponse<>(API_STATUS_SUCCESS, "AI assist generated",
                listingAssistService.generate(sellerPersonId, requestHeader, request)));
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<APIResponse<ListingAssistGenerateResponse>> getJob(
            RequestHeader requestHeader,
            @PathVariable UUID jobId) throws BadDataException {
        UUID sellerPersonId = accessHelper.requireSellerPersonId(requestHeader);
        return ResponseEntity.ok(new APIResponse<>(API_STATUS_SUCCESS, "Job fetched",
                listingAssistService.getJob(sellerPersonId, jobId)));
    }
}
