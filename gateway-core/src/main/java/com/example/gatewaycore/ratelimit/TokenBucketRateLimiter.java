package com.example.gatewaycore.ratelimit;

public class TokenBucketRateLimiter {
    private final long capacity;
    private final double refillTokenPerSecond;
    private double tokens;
    private long lastRefillNanos;

    public TokenBucketRateLimiter(long capacity, double refillTokenPerSecond) {
        this.capacity = capacity;
        this.refillTokenPerSecond = refillTokenPerSecond;
        tokens = capacity;
        lastRefillNanos = System.nanoTime();

    }

    public boolean tryConsume() {
        refillTokens();
        if (tokens >= 1) {
            tokens -= 1;
            return true;
        } else {
            return false;
        }
    }

    private void refillTokens() {
        long now = System.nanoTime();
        tokens += refillTokenPerSecond * ((double) (now - lastRefillNanos) / 1_000_000_000.0);
        tokens = Math.min(tokens, capacity);
        lastRefillNanos = now;
    }

}
