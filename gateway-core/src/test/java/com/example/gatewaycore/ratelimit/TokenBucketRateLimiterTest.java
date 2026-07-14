package com.example.gatewaycore.ratelimit;

import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import  static org.junit.jupiter.api.Assertions.assertEquals;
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
        fakeTime.addAndGet(600_000_000L);   // 600ms
        assertTrue(limiter.tryConsume());
    }

    @Test
    void concurrentAccessDoesNotOverConsume() throws InterruptedException {
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(1000, 0.000001);
        int threadCount = 100;
        int attemptsPerThread = 100;
        AtomicInteger successCount = new AtomicInteger(0);

        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    for (int j = 0; j < attemptsPerThread; j++) {
                        if (limiter.tryConsume()) {
                            successCount.incrementAndGet();
                        }
                    }
                });
            }
            executor.shutdown();
            assertTrue(executor.awaitTermination(3, TimeUnit.SECONDS),
                    "İşler 3 saniyede tamamlanamadı");        }

        assertEquals(1000, successCount.get());
    }
}