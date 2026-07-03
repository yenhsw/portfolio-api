package com.portfolio.infrastructure.security;

import com.portfolio.config.ContactProperties;
import com.portfolio.shared.exception.BusinessException;
import com.portfolio.shared.response.ApiError;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ContactRateLimiter {

    private final int maxAttempts;
    private final long windowSeconds;
    private final Map<String, AttemptWindow> attempts = new ConcurrentHashMap<>();

    public ContactRateLimiter(ContactProperties contactProperties) {
        this.maxAttempts = contactProperties.getRateLimit();
        this.windowSeconds = contactProperties.getRateWindowSeconds();
    }

    public void check(String clientKey) {
        Instant now = Instant.now();
        AttemptWindow window = attempts.compute(clientKey, (key, existing) -> {
            if (existing == null || existing.isExpired(now, windowSeconds)) {
                return new AttemptWindow(now, 1);
            }
            existing.increment();
            return existing;
        });

        if (window.count > maxAttempts) {
            throw new BusinessException(ApiError.RATE_LIMIT, "Too many contact requests. Please try again later.");
        }
    }

    private static final class AttemptWindow {
        private final Instant startedAt;
        private int count;

        private AttemptWindow(Instant startedAt, int count) {
            this.startedAt = startedAt;
            this.count = count;
        }

        private void increment() {
            count++;
        }

        private boolean isExpired(Instant now, long windowSeconds) {
            return startedAt.plusSeconds(windowSeconds).isBefore(now);
        }
    }
}
