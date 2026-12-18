
package com.smartqueue.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.smartqueue.dto.AuthResponse;
import com.smartqueue.dto.LoginRequest;
import com.smartqueue.dto.RegisterRequest;
import com.smartqueue.dto.VerifyRegistrationRequest;

import com.smartqueue.entity.Customer;
import com.smartqueue.entity.RegistrationOtp;
import com.smartqueue.entity.Role;
import com.smartqueue.entity.User;

import com.smartqueue.exception.ConflictException;

import com.smartqueue.repository.CustomerRepository;
import com.smartqueue.repository.RegistrationOtpRepository;
import com.smartqueue.repository.UserRepository;

import com.smartqueue.security.JwtUtil;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    CustomerRepository customerRepository;

    @Mock
    RegistrationOtpRepository otpRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    AuthenticationManager authenticationManager;

    @Mock
    JwtUtil jwtUtil;

    @Mock
    EmailService emailService;

    @InjectMocks
    AuthService authService;


    // TEST 1: Send registration OTP
    @Test
    void sendRegistrationOtpSuccessfully() {

        RegisterRequest request = new RegisterRequest(
            "Anil Kumar",
            "Anil@Bank.com",
            "Secret123",
            "9876543210"
        );

        when(userRepository.existsByEmail("anil@bank.com"))
            .thenReturn(false);

        when(otpRepository.findByEmail("anil@bank.com"))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
            .thenReturn("HASH");

        authService.sendRegistrationOtp(request);

        verify(otpRepository).save(any(RegistrationOtp.class));

        verify(emailService).sendVerificationCode(
            eq("anil@bank.com"),
            anyString()
        );
    }


    // TEST 2: Reject duplicate email
    @Test
    void sendRegistrationOtpRejectsDuplicateEmail() {

        when(userRepository.existsByEmail("anil@bank.com"))
            .thenReturn(true);

        RegisterRequest request = new RegisterRequest(
            "Anil",
            "anil@bank.com",
            "Secret123",
            null
        );

        assertThrows(
            ConflictException.class,
            () -> authService.sendRegistrationOtp(request)
        );

        verify(otpRepository, never()).save(any());
        verify(emailService, never())
            .sendVerificationCode(anyString(), anyString());
    }


    // TEST 3: Verify OTP and create customer
    @Test
    void verifyOtpCreatesCustomerSuccessfully() {

        RegistrationOtp otp = new RegistrationOtp();

        otp.setEmail("anil@bank.com");
        otp.setFullName("Anil Kumar");
        otp.setPasswordHash("PASSWORD_HASH");
        otp.setPhone("9876543210");
        otp.setOtpHash("OTP_HASH");
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otp.setAttempts(0);

        when(otpRepository.findByEmail("anil@bank.com"))
            .thenReturn(Optional.of(otp));

        when(passwordEncoder.matches("123456", "OTP_HASH"))
            .thenReturn(true);

        when(userRepository.existsByEmail("anil@bank.com"))
            .thenReturn(false);

        when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(5L);
                return user;
            });

        when(jwtUtil.generateToken(
            "anil@bank.com", Role.CUSTOMER, 5L
        )).thenReturn("jwt");

        AuthResponse response =
            authService.verifyRegistrationOtp(
                new VerifyRegistrationRequest(
                    "anil@bank.com",
                    "123456"
                )
            );

        assertEquals("jwt", response.token());
        assertEquals(Role.CUSTOMER, response.role());
        assertEquals("anil@bank.com", response.email());

        verify(customerRepository).save(any(Customer.class));
        verify(otpRepository).delete(otp);
    }


    // TEST 4: Reject incorrect OTP
    @Test
    void verifyOtpRejectsInvalidOtp() {

        RegistrationOtp otp = new RegistrationOtp();

        otp.setEmail("anil@bank.com");
        otp.setOtpHash("OTP_HASH");
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otp.setAttempts(0);

        when(otpRepository.findByEmail("anil@bank.com"))
            .thenReturn(Optional.of(otp));

        when(passwordEncoder.matches("999999", "OTP_HASH"))
            .thenReturn(false);

        assertThrows(
            RuntimeException.class,
            () -> authService.verifyRegistrationOtp(
                new VerifyRegistrationRequest(
                    "anil@bank.com",
                    "999999"
                )
            )
        );

        assertEquals(1, otp.getAttempts());

        verify(otpRepository).save(otp);
        verify(userRepository, never()).save(any());
    }


    // TEST 5: Existing login functionality
    @Test
    void loginReturnsTokenForValidCredentials() {

        User user = new User();

        user.setId(9L);
        user.setEmail("staff@bank.com");
        user.setFullName("Staff One");
        user.setRole(Role.STAFF);

        when(userRepository.findByEmail("staff@bank.com"))
            .thenReturn(Optional.of(user));

        when(jwtUtil.generateToken(
            "staff@bank.com", Role.STAFF, 9L
        )).thenReturn("jwt-staff");

        AuthResponse response = authService.login(
            new LoginRequest("staff@bank.com", "Staff@123")
        );

        assertEquals("jwt-staff", response.token());
        assertEquals(Role.STAFF, response.role());
    }


    // TEST 6: Login rejects incorrect password
    @Test
    void loginPropagatesBadCredentials() {

        when(authenticationManager.authenticate(any()))
            .thenThrow(
                new BadCredentialsException("bad")
            );

        assertThrows(
            BadCredentialsException.class,
            () -> authService.login(
                new LoginRequest("x@bank.com", "wrong")
            )
        );
    }
}
