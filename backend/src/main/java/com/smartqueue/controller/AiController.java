package com.smartqueue.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.AiChatRequest;
import com.smartqueue.dto.AiChatResponse;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.service.AiScopeValidator;
import com.smartqueue.service.AiScopeValidator.ScopeDecision;
import com.smartqueue.service.AiService;
import com.smartqueue.service.TokenService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiScopeValidator scopeValidator;
    private final AiService aiService;
    private final TokenService tokenService;

    public AiController(
            AiScopeValidator scopeValidator,
            AiService aiService,
            TokenService tokenService) {
        this.scopeValidator = scopeValidator;
        this.aiService = aiService;
        this.tokenService = tokenService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
            @Valid @RequestBody AiChatRequest request,
            Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401)
                    .body(new AiChatResponse("Please log in to use the chatbot."));
        }

        String message = request.message() == null ? "" : request.message().trim();
        if (message.isEmpty()) {
            return ResponseEntity.ok(new AiChatResponse(AiService.OUT_OF_SCOPE_RESPONSE));
        }

        // Dedicated backend scope validation before any response generation or DB lookup.
        ScopeDecision decision = scopeValidator.validateScope(message);
        if (decision != ScopeDecision.RELATED) {
            return ResponseEntity.ok(new AiChatResponse(AiService.OUT_OF_SCOPE_RESPONSE));
        }

        String email = principal.getName();
        AiService.Intent intent = aiService.understandQuestion(message);

        String reply;
        switch (intent) {
            case TOKEN_HISTORY:
                List<TokenResponse> history = tokenService.myTokens(email);
                reply = formatTokenHistory(history);
                break;

            case ACTIVE_TOKENS:
                List<TokenResponse> activeTokens = tokenService.myActiveTokens(email);
                reply = formatActiveTokens(activeTokens);
                break;

            case QUEUE_STATUS:
                List<TokenResponse> queueTokens = tokenService.myActiveTokens(email);
                reply = formatQueueStatus(queueTokens);
                break;

            default:
                reply = aiService.askQuestion(message);
                break;
        }

        return ResponseEntity.ok(new AiChatResponse(reply));
    }

    private String formatTokenHistory(List<TokenResponse> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return "You have not generated any tokens yet.";
        }

        StringBuilder answer = new StringBuilder();
        answer.append("Here are all your token details:\n\n");

        for (TokenResponse token : tokens) {
            appendTokenDetails(answer, token);
            answer.append("\n--------------------------\n\n");
        }

        answer.append("Total tokens: ").append(tokens.size());
        return answer.toString();
    }

    private String formatActiveTokens(List<TokenResponse> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return "You currently do not have any active tokens. You can generate a new token from your dashboard.";
        }

        StringBuilder answer = new StringBuilder();
        answer.append("Here are your active token details:\n\n");

        for (TokenResponse token : tokens) {
            appendTokenDetails(answer, token);
            answer.append("\n");
        }

        return answer.toString();
    }

    private String formatQueueStatus(List<TokenResponse> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return "You currently do not have an active token in the queue.";
        }

        StringBuilder answer = new StringBuilder();
        answer.append("Here is your current queue information:\n\n");

        for (TokenResponse token : tokens) {
            appendTokenDetails(answer, token);

            if (token.status() == TokenStatus.WAITING) {
                if (token.position() > 0) {
                    answer.append("Queue position: ").append(token.position()).append("\n");
                }
                answer.append("People ahead: ").append(token.peopleAhead()).append("\n");
                answer.append("Estimated waiting time: ").append(token.estimatedWaitMinutes()).append(" minutes\n");
                if (token.nowServing() != null) {
                    answer.append("Currently being called/served: ").append(token.nowServing()).append("\n");
                }
                if (token.position() == 1) {
                    answer.append("You are next in the queue!\n");
                }
                answer.append("Note: Waiting time is an estimate, not a guarantee.\n");
            } else if (token.status() == TokenStatus.CALLED) {
                answer.append("Your token has been called. Please proceed to your counter.\n");
            } else if (token.status() == TokenStatus.SERVING) {
                answer.append("Your service is currently in progress.\n");
            }

            answer.append("\n--------------------------\n\n");
        }

        return answer.toString();
    }

    private void appendTokenDetails(StringBuilder answer, TokenResponse token) {
        answer.append("Token number: ").append(token.tokenNumber()).append("\n");
        answer.append("Service: ").append(token.serviceName()).append("\n");
        answer.append("Branch: ").append(token.branchName()).append("\n");
        answer.append("Status: ").append(token.status()).append("\n");
        answer.append("Business date: ").append(token.businessDate()).append("\n");

        if (token.status() == TokenStatus.WAITING && token.position() > 0) {
            answer.append("Queue position: ").append(token.position()).append("\n");
        }
        if (token.createdAt() != null) {
            answer.append("Created at: ").append(token.createdAt()).append("\n");
        }
    }
}
