// src/test/java/com/cpo/syntax_checker/RateLimitServiceTest.java
package com.cpo.syntax_checker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitServiceTest {

    @InjectMocks
    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testIsRateLimitExceeded() {
        for (int i = 0; i < 10; i++) {
            assertFalse(rateLimitService.isRateLimitExceeded());
        }
        assertTrue(rateLimitService.isRateLimitExceeded());
    }

    @Test
    void testIncrementCallCountAfterPayment() {
        rateLimitService.incrementCallCountAfterPayment();
        assertEquals(100, rateLimitService.getRemainingCalls());
    }

    @Test
    void testGetTotalCalls() {
        rateLimitService.isRateLimitExceeded();
        assertEquals(1, rateLimitService.getTotalCalls());
    }

    @Test
    void testGetRemainingCalls() {
        assertEquals(10, rateLimitService.getRemainingCalls());
        rateLimitService.isRateLimitExceeded();
        assertEquals(9, rateLimitService.getRemainingCalls());
    }

    @Test
    void testResetRemainingCalls() {
        rateLimitService.isRateLimitExceeded();
        rateLimitService.resetRemainingCalls();
        assertEquals(10, rateLimitService.getRemainingCalls());
    }
}