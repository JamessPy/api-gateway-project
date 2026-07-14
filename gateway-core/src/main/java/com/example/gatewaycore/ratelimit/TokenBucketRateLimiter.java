package com.example.gatewaycore.ratelimit;

import java.util.function.Supplier;

public class TokenBucketRateLimiter {
    private final long capacity;
    private final double refillTokenPerSecond;
    private double tokens;
    private long lastRefillNanos;
    private final Supplier<Long> clock;

    public TokenBucketRateLimiter(long capacity, double refillTokenPerSecond) {
        this(capacity, refillTokenPerSecond, System::nanoTime);
    }

    TokenBucketRateLimiter(long capacity, double refillTokenPerSecond, Supplier<Long> clock) {
        this.capacity = capacity;
        this.refillTokenPerSecond = refillTokenPerSecond;
        this.clock = clock;
        this.tokens = capacity;
        this.lastRefillNanos = clock.get();

    }

    public synchronized boolean tryConsume() {
        refillTokens();
        if (tokens >= 1) {
            tokens -= 1;
            return true;
        } else {
            return false;
        }
    }

    private void refillTokens() {
        long now = clock.get();
        tokens += refillTokenPerSecond * ((double) (now - lastRefillNanos) / 1_000_000_000.0);
        tokens = Math.min(tokens, capacity);
        lastRefillNanos = now;
    }

}
