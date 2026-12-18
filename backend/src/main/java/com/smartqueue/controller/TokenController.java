package com.smartqueue.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.TokenRequest;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.service.TokenService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tokens")
public class TokenController {

    private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse generate(@Valid @RequestBody TokenRequest request, Principal principal) {
        return tokenService.generateToken(principal.getName(), request);
    }

    @GetMapping("/my")
    public List<TokenResponse> myTokens(Principal principal) {
        return tokenService.myTokens(principal.getName());
    }

    @GetMapping("/my/active")
    public List<TokenResponse> myActiveTokens(Principal principal) {
        return tokenService.myActiveTokens(principal.getName());
    }

    @GetMapping("/{id}")
    public TokenResponse getToken(@PathVariable Long id, Authentication authentication) {
        boolean privileged = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF") || a.getAuthority().equals("ROLE_ADMIN"));
        return tokenService.getToken(id, authentication.getName(), privileged);
    }

    @PutMapping("/{id}/cancel")
    public TokenResponse cancel(@PathVariable Long id, Principal principal) {
        return tokenService.cancelToken(principal.getName(), id);
    }
}
