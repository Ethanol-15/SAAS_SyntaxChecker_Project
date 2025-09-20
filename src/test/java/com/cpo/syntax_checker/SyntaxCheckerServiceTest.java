// src/test/java/com/cpo/syntax_checker/SyntaxCheckerServiceTest.java
package com.cpo.syntax_checker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SyntaxCheckerServiceTest {

    @Mock
    private RateLimitService rateLimitService;

    @InjectMocks
    private SyntaxCheckerService syntaxCheckerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckSyntax() {
        SyntaxCheckerRequest request = new SyntaxCheckerRequest("int a = 5;");
        when(rateLimitService.getRemainingCalls()).thenReturn(10);
        when(rateLimitService.isRateLimitExceeded()).thenReturn(false);

        String result = syntaxCheckerService.checkSyntax(request);
        assertEquals("Valid", result);
    }

    @Test
    void testCheckSyntaxRateLimitExceeded() {
        SyntaxCheckerRequest request = new SyntaxCheckerRequest("int a = 5;");
        when(rateLimitService.getRemainingCalls()).thenReturn(10);
        when(rateLimitService.isRateLimitExceeded()).thenReturn(true);

        String result = syntaxCheckerService.checkSyntax(request);
        assertEquals("API calls per minute is exceeded, wait for cooldown.", result);
    }

    @Test
    void testCheckSyntaxNoRemainingCalls() {
        SyntaxCheckerRequest request = new SyntaxCheckerRequest("int a = 5;");
        when(rateLimitService.getRemainingCalls()).thenReturn(0);

        String result = syntaxCheckerService.checkSyntax(request);
        assertEquals("You have used up all your API calls. Please purchase more API calls.", result);
    }

    @Test
    void testGetTotalCalls() {
        when(rateLimitService.getTotalCalls()).thenReturn(5);
        assertEquals(5, syntaxCheckerService.getTotalCalls());
    }

    @Test
    void testResetTotalCalls() {
        syntaxCheckerService.resetTotalCalls();
        verify(rateLimitService, times(1)).resetRemainingCalls();
    }

    @Test
    void testGetRemainingCalls() {
        when(rateLimitService.getRemainingCalls()).thenReturn(10);
        assertEquals(10, syntaxCheckerService.getRemainingCalls());
    }
}
