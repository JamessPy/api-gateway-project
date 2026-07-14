package com.example.gatewaycore.ratelimit;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenBucketRateLimiterTest {
    AtomicLong fakeTime = new AtomicLong(0);

    @Test
    void newBucketAllowsFirstRequest() {
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5, 1);
        assertTrue(limiter.tryConsume());
    }

    @Test
    void bucketRejectsWhenTokensExhausted() {
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5, 1);

        assertTrue(limiter.tryConsume());
        assertTrue(limiter.tryConsume());
        assertTrue(limiter.tryConsume());
        assertTrue(limiter.tryConsume());
        assertTrue(limiter.tryConsume());
        assertFalse(limiter.tryConsume());
    }

    @Test
    void refillAddsTokensOverTime() {
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(1, 2, fakeTime::get);
        assertTrue(limiter.tryConsume());
        assertFalse(limiter.tryConsume());
        fakeTime.addAndGet(600_000_000L);   // "600ms
        assertTrue(limiter.tryConsume());
    }
}