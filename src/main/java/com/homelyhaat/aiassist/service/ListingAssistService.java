package com.homelyhaat.aiassist.service;

import java.util.UUID;

import com.evxperio.common.dto.RequestHeader;
import com.homelyhaat.aiassist.dto.ListingAssistGenerateRequest;
import com.homelyhaat.aiassist.dto.ListingAssistGenerateResponse;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteRequest;
import com.homelyhaat.aiassist.dto.ListingAssistQuoteResponse;
import com.homelyhaat.common.exception.BadDataException;

public interface ListingAssistService {

    ListingAssistQuoteResponse quote(UUID sellerPersonId, RequestHeader requestHeader,
            ListingAssistQuoteRequest request) throws BadDataException;

    ListingAssistGenerateResponse generate(UUID sellerPersonId, RequestHeader requestHeader,
            ListingAssistGenerateRequest request) throws BadDataException;

    ListingAssistGenerateResponse getJob(UUID sellerPersonId, UUID jobId) throws BadDataException;
}
