package com.urlshortener.service;

import com.urlshortener.exception.RateLimitExceededException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory per-IP rate limiting using Bucket4j.
 * No Redis needed — buckets live in a ConcurrentHashMap.
 * Default: 20 requests per 60 seconds per IP.
 */
@Service
@Slf4j
public class RateLimiterService {

    @Value("${app.rate-limit.capacity:20}")
    private int capacity;

    @Value("${app.rate-limit.refill-tokens:20}")
    private int refillTokens;

    @Value("${app.rate-limit.refill-duration-seconds:60}")
    private int refillDurationSeconds;

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void checkLimit(String ip) {
        Bucket bucket = buckets.computeIfAbsent(ip, this::newBucket);
        if (!bucket.tryConsume(1)) {
            log.warn("Rate limit exceeded for IP: {}", ip);
            throw new RateLimitExceededException(ip);
        }
    }

    private Bucket newBucket(String ip) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillGreedy(refillTokens, Duration.ofSeconds(refillDurationSeconds))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }
}
