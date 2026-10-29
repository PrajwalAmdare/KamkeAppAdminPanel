package com.KAMKEAPP.securityConfig;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class RequestRateLimiter {

    private static class WindowBucket {
        long windowStart;
        AtomicInteger count;

        WindowBucket(long start) {
            this.windowStart = start;
            this.count = new AtomicInteger(1);
        }
    }

    private final ConcurrentHashMap<String, WindowBucket> buckets = new ConcurrentHashMap<>();
    private final int maxRequestsPerWindow;
    private final long windowDurationMillis;

    public RequestRateLimiter() {
        this(30, 60000L); // 30 requests per minute default
    }

    public RequestRateLimiter(int maxRequests, long windowDurationMillis) {
        this.maxRequestsPerWindow = maxRequests;
        this.windowDurationMillis = windowDurationMillis;
    }

    public boolean tryAcquire(String key) {
        long now = System.currentTimeMillis();
        WindowBucket bucket = buckets.compute(key, (k, existing) -> {
            if (existing == null || now - existing.windowStart > windowDurationMillis) {
                return new WindowBucket(now);
            }
            existing.count.incrementAndGet();
            return existing;
        });

        // Periodic cleanup of stale buckets if map gets large
        if (buckets.size() > 5000) {
            buckets.entrySet().removeIf(entry -> now - entry.getValue().windowStart > windowDurationMillis);
        }

        return bucket.count.get() <= maxRequestsPerWindow;
    }
}
