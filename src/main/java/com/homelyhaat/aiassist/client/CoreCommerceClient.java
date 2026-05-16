package com.homelyhaat.aiassist.client;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import com.homelyhaat.aiassist.config.CoreCommerceClientProperties;
import com.homelyhaat.aiassist.exception.InsufficientCreditsException;
import com.homelyhaat.aiassist.web.filter.InternalServiceApiKeyFilter;
import com.homelyhaat.common.dto.APIResponse;

@Component
public class CoreCommerceClient {

    private final RestTemplate restTemplate;
    private final CoreCommerceClientProperties properties;

    public CoreCommerceClient(RestTemplate restTemplate, CoreCommerceClientProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public BigDecimal fetchAvailableCredits(UUID sellerPersonId) {
        if (!properties.isEnabled()) {
            return new BigDecimal("999999.00");
        }
        String url = properties.getBaseUrl() + "/internal/ai-assist/sellers/" + sellerPersonId + "/credits/balance";
        APIResponse<CoreCreditBalanceResponse> body = exchange(url, HttpMethod.GET, null,
                new ParameterizedTypeReference<APIResponse<CoreCreditBalanceResponse>>() {
                });
        if (body == null || body.getData() == null || body.getData().getAvailableBalanceInr() == null) {
            return BigDecimal.ZERO;
        }
        return body.getData().getAvailableBalanceInr();
    }

    public CoreCreditDebitResponse debitCredits(UUID sellerPersonId, CoreCreditDebitRequest request) {
        if (!properties.isEnabled()) {
            CoreCreditDebitResponse mock = new CoreCreditDebitResponse();
            mock.setDebitReference("MOCK-" + request.getJobId());
            mock.setDebitedAmountInr(request.getAmountInr());
            mock.setRemainingBalanceInr(new BigDecimal("999999.00"));
            return mock;
        }
        String url = properties.getBaseUrl() + "/internal/ai-assist/sellers/" + sellerPersonId + "/credits/debit";
        try {
            APIResponse<CoreCreditDebitResponse> body = exchange(url, HttpMethod.POST, request,
                    new ParameterizedTypeReference<APIResponse<CoreCreditDebitResponse>>() {
                    });
            if (body == null || body.getData() == null) {
                throw new IllegalStateException("Core debit returned empty body");
            }
            return body.getData();
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode().value() == 402 || e.getStatusCode().value() == 400) {
                throw new InsufficientCreditsException(request.getAmountInr(), BigDecimal.ZERO);
            }
            throw new IllegalStateException("Core credit debit failed: " + e.getResponseBodyAsString(), e);
        }
    }

    private <T> APIResponse<T> exchange(String url, HttpMethod method, Object body,
            ParameterizedTypeReference<APIResponse<T>> type) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (properties.getApiKey() != null && !properties.getApiKey().isBlank()) {
            headers.set(InternalServiceApiKeyFilter.HEADER_NAME, properties.getApiKey());
        }
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        ResponseEntity<APIResponse<T>> response = restTemplate.exchange(url, method, entity, type);
        return response.getBody();
    }
}
