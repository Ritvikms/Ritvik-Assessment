package com.urlshortner.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiter {

    private final int maxRequestsPerMinute;
    private final ConcurrentHashMap<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private long lastResetTime = System.currentTimeMillis();

    public RateLimiter(int maxRequestsPerMinute) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    public synchronized boolean allowRequest(String clientId) {
        long now = System.currentTimeMillis();

        if (now - lastResetTime > 60_000) {
            requestCounts.clear();
            lastResetTime = now;
        }

        AtomicInteger count = requestCounts.computeIfAbsent(clientId, k -> new AtomicInteger(0));
        if (count.incrementAndGet() > maxRequestsPerMinute) {
            return false;
        }
        return true;
    }
}
