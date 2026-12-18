
package com.smartqueue.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.smartqueue.dto.AuthResponse;
import com.smartqueue.dto.LoginRequest;
import com.smartqueue.dto.RegisterRequest;
import com.smartqueue.dto.UserResponse;
import com.smartqueue.dto.VerifyRegistrationRequest;
import com.smartqueue.dto.ForgotPasswordRequest;
import com.smartqueue.dto.ResetPasswordRequest;
import com.smartqueue.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Send registration OTP
    @PostMapping("/register/send-otp")
    @ResponseStatus(HttpStatus.OK)
    public String sendOtp(
            @Valid @RequestBody RegisterRequest request) {

        authService.sendRegistrationOtp(request);
        return "OTP sent successfully to your email";
    }

    // Verify registration OTP and create customer account
    @PostMapping("/register/verify-otp")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse verifyOtp(
            @Valid @RequestBody VerifyRegistrationRequest request) {

        return authService.verifyRegistrationOtp(request);
    }

    // Customer login
    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }

    // Forgot password: send OTP
    @PostMapping("/forgot-password/send-otp")
    @ResponseStatus(HttpStatus.OK)
    public String sendForgotPasswordOtp(
            @Valid @RequestBody ForgotPasswordRequest request) {

        authService.sendPasswordResetOtp(request);

        return "Password reset OTP sent successfully to your email";
    }

    // Forgot password: verify OTP and update password
    @PostMapping("/forgot-password/reset")
    @ResponseStatus(HttpStatus.OK)
    public String resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        authService.resetPassword(request);

        return "Password reset successfully. Please login with your new password.";
    }

    // Get logged-in user profile
    @GetMapping("/me")
    public UserResponse me(Principal principal) {
        return authService.me(principal.getName());
    }
}
