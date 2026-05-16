package com.homelyhaat.aiassist.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Service;

import com.evxperio.common.logging.CommonLogger;
import com.homelyhaat.aiassist.config.AiAssistAdminRateLimitProperties;
import com.homelyhaat.aiassist.exception.AiAssistRateLimitException;

@Service
public class AiAssistAdminRateLimitService {

    private static final CommonLogger logger = new CommonLogger(AiAssistAdminRateLimitService.class);

    private final AiAssistAdminRateLimitProperties properties;
    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public AiAssistAdminRateLimitService(AiAssistAdminRateLimitProperties properties) {
        this.properties = properties;
    }

    public void checkAllowed(UUID adminPersonId, String operation) {
        if (!properties.isEnabled() || adminPersonId == null) {
            return;
        }
        String key = adminPersonId + ":" + operation;
        long windowMs = properties.getWindowMs();
        int maxRequests = properties.getRequestsPerWindow();

        WindowCounter counter = counters.compute(key, (k, existing) -> {
            long now = System.currentTimeMillis();
            if (existing == null || now - existing.windowStart > windowMs) {
                return new WindowCounter(now);
            }
            return existing;
        });

        int count = counter.count.incrementAndGet();
        if (count > maxRequests) {
            logger.warn("Admin AI assist rate limit exceeded - personId: {}, operation: {}, count: {}",
                    adminPersonId, operation, count);
            throw new AiAssistRateLimitException(
                    "Admin AI assist rate limit exceeded. Try again in " + (windowMs / 1000) + " seconds.");
        }
    }

    private static final class WindowCounter {
        final long windowStart;
        final AtomicInteger count = new AtomicInteger(0);

        WindowCounter(long windowStart) {
            this.windowStart = windowStart;
        }
    }
}
