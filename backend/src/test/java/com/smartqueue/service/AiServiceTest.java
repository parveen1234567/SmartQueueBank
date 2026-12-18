package com.smartqueue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import com.smartqueue.service.AiService.Intent;

class AiServiceTest {

    private ChatClient chatClient;
    private AiService aiService;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        aiService = new AiService(chatClient, true);
    }

    @Test
    void routesConceptualQuestionsDirectlyToGeneralWithoutExtraLlmCall() {
        assertEquals(Intent.GENERAL, aiService.understandQuestion("How are tokens generated?"));
        assertEquals(Intent.GENERAL, aiService.understandQuestion("How does the queue system work?"));
        assertEquals(Intent.GENERAL, aiService.understandQuestion("How is waiting time calculated?"));
        assertEquals(Intent.GENERAL, aiService.understandQuestion("How do I check my queue position?"));
        assertEquals(Intent.GENERAL, aiService.understandQuestion("Explain the Smart Queue application architecture."));
        assertEquals(Intent.GENERAL, aiService.understandQuestion("What features are available in the admin dashboard?"));
        assertEquals(Intent.GENERAL, aiService.understandQuestion("Explain queue management in Smart Queue."));

        verify(chatClient, never()).prompt();
    }

    @Test
    void routesClearPersonalQueriesWithoutExtraLlmCall() {
        assertEquals(Intent.ACTIVE_TOKENS, aiService.understandQuestion("What is my current token?"));
        assertEquals(Intent.QUEUE_STATUS, aiService.understandQuestion("How many people are ahead of me?"));
        assertEquals(Intent.TOKEN_HISTORY, aiService.understandQuestion("Show my token history"));

        verify(chatClient, never()).prompt();
    }

    @Test
    void askQuestionHandlesNullAndFailuresSafely() {
        assertEquals(AiService.OUT_OF_SCOPE_RESPONSE, aiService.askQuestion("   "));

        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenThrow(new RuntimeException("Provider timeout"));
        String reply = aiService.askQuestion("How are tokens generated?");
        assertTrue(reply.contains("temporarily unavailable"));
    }
}
