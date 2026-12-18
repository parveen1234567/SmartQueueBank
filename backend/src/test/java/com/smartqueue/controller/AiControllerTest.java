package com.smartqueue.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.smartqueue.dto.AiChatRequest;
import com.smartqueue.dto.AiChatResponse;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.service.AiScopeValidator;
import com.smartqueue.service.AiScopeValidator.ScopeDecision;
import com.smartqueue.service.AiService;
import com.smartqueue.service.AiService.Intent;
import com.smartqueue.service.TokenService;

class AiControllerTest {

    private AiScopeValidator scopeValidator;
    private AiService aiService;
    private TokenService tokenService;
    private AiController controller;
    private Principal principal;

    @BeforeEach
    void setUp() {
        scopeValidator = mock(AiScopeValidator.class);
        aiService = mock(AiService.class);
        tokenService = mock(TokenService.class);
        controller = new AiController(scopeValidator, aiService, tokenService);
        principal = () -> "customer@smartqueue.com";
    }

    @Test
    void rejectsUnrelatedQuestionBeforeCallingGenerationOrTokenService() {
        when(scopeValidator.validateScope("Explain Java.")).thenReturn(ScopeDecision.UNRELATED);

        ResponseEntity<AiChatResponse> res = controller.chat(new AiChatRequest("Explain Java."), principal);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertEquals(AiService.OUT_OF_SCOPE_RESPONSE, res.getBody().reply());
        verify(aiService, never()).understandQuestion(anyString());
        verify(aiService, never()).askQuestion(anyString());
        verify(tokenService, never()).myActiveTokens(anyString());
        verify(tokenService, never()).myTokens(anyString());
    }

    @Test
    void routesRelatedGeneralQuestionToAiService() {
        when(scopeValidator.validateScope("How are tokens generated?")).thenReturn(ScopeDecision.RELATED);
        when(aiService.understandQuestion("How are tokens generated?")).thenReturn(Intent.GENERAL);
        when(aiService.askQuestion("How are tokens generated?"))
                .thenReturn("SmartQueueBank generates tokens using a daily sequence row lock.");

        ResponseEntity<AiChatResponse> res = controller.chat(new AiChatRequest("How are tokens generated?"), principal);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertTrue(res.getBody().reply().contains("daily sequence"));
        verify(aiService).askQuestion("How are tokens generated?");
    }

    @Test
    void routesRelatedActiveTokenQuestionToTokenService() {
        when(scopeValidator.validateScope("What is my current token?")).thenReturn(ScopeDecision.RELATED);
        when(aiService.understandQuestion("What is my current token?")).thenReturn(Intent.ACTIVE_TOKENS);
        when(tokenService.myActiveTokens("customer@smartqueue.com")).thenReturn(List.of(
                new TokenResponse(1L, "CD-003", TokenStatus.WAITING, LocalDate.now(),
                        1L, "Main Branch", 1L, "Cash Deposit", "CD",
                        null, null, "Demo Customer", 3, 2, 4, "CD-001",
                        LocalDateTime.now(), null, null, null)
        ));

        ResponseEntity<AiChatResponse> res = controller.chat(new AiChatRequest("What is my current token?"), principal);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        assertTrue(res.getBody().reply().contains("CD-003"));
        verify(aiService, never()).askQuestion(anyString());
    }

    @Test
    void returnsUnauthorizedWhenPrincipalMissing() {
        ResponseEntity<AiChatResponse> res = controller.chat(new AiChatRequest("How are tokens generated?"), null);
        assertEquals(HttpStatus.UNAUTHORIZED, res.getStatusCode());
    }
}
