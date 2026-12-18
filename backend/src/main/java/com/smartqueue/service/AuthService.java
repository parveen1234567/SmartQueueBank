
package com.smartqueue.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.AuthResponse;
import com.smartqueue.dto.LoginRequest;
import com.smartqueue.dto.RegisterRequest;
import com.smartqueue.dto.UserResponse;
import com.smartqueue.dto.VerifyRegistrationRequest;
import com.smartqueue.dto.ForgotPasswordRequest;
import com.smartqueue.dto.ResetPasswordRequest;

import com.smartqueue.entity.Customer;
import com.smartqueue.entity.RegistrationOtp;
import com.smartqueue.entity.Role;
import com.smartqueue.entity.User;
import com.smartqueue.entity.PasswordResetOtp;

import com.smartqueue.exception.BadRequestException;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;

import com.smartqueue.repository.CustomerRepository;
import com.smartqueue.repository.RegistrationOtpRepository;
import com.smartqueue.repository.UserRepository;
import com.smartqueue.repository.PasswordResetOtpRepository;

import com.smartqueue.security.JwtUtil;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final RegistrationOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final PasswordResetOtpRepository passwordResetOtpRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            RegistrationOtpRepository otpRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil,
            EmailService emailService,
            PasswordResetOtpRepository passwordResetOtpRepository) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
        this.passwordResetOtpRepository = passwordResetOtpRepository;
    }

    // STEP 1: Generate and send registration OTP
    @Transactional
    public void sendRegistrationOtp(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "An account with this email already exists");
        }

        RegistrationOtp existing =
                otpRepository.findByEmail(email).orElse(null);

        // Allow resend only after 60 seconds
        if (existing != null &&
                existing.getCreatedAt().isAfter(
                        LocalDateTime.now().minusSeconds(60))) {

            throw new BadRequestException(
                    "Please wait 60 seconds before requesting another OTP");
        }

        // Generate 6-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1000000));

        RegistrationOtp registrationOtp =
                existing != null ? existing : new RegistrationOtp();

        registrationOtp.setEmail(email);
        registrationOtp.setFullName(request.fullName().trim());

        registrationOtp.setPasswordHash(
                passwordEncoder.encode(request.password()));

        registrationOtp.setPhone(
                request.phone() == null || request.phone().isBlank()
                        ? null
                        : request.phone().trim());

        // Store hashed OTP
        registrationOtp.setOtpHash(passwordEncoder.encode(otp));

        // OTP expires after 5 minutes
        registrationOtp.setExpiresAt(
                LocalDateTime.now().plusMinutes(5));

        registrationOtp.setAttempts(0);
        registrationOtp.setCreatedAt(LocalDateTime.now());

        otpRepository.save(registrationOtp);

        // Send registration OTP email
        try {
            emailService.sendVerificationCode(email, otp);
        } catch (Exception ex) {
            otpRepository.delete(registrationOtp);

            throw new BadRequestException(
                    "Unable to send OTP. Please check email configuration.");
        }
    }

    // STEP 2: Verify registration OTP and register customer
    @Transactional(noRollbackFor = BadRequestException.class)
    public AuthResponse verifyRegistrationOtp(
            VerifyRegistrationRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        RegistrationOtp registrationOtp =
                otpRepository.findByEmail(email)
                        .orElseThrow(() -> new BadRequestException(
                                "OTP not found. Please register again."));

        // Check expiry
        if (registrationOtp.getExpiresAt().isBefore(LocalDateTime.now())) {
            otpRepository.delete(registrationOtp);

            throw new BadRequestException(
                    "OTP expired. Please request a new OTP.");
        }

        // Maximum 5 attempts
        if (registrationOtp.getAttempts() >= 5) {
            otpRepository.delete(registrationOtp);

            throw new BadRequestException(
                    "Maximum OTP attempts exceeded. Request a new OTP.");
        }

        // Verify OTP
        if (!passwordEncoder.matches(
                request.otp(),
                registrationOtp.getOtpHash())) {

            registrationOtp.setAttempts(
                    registrationOtp.getAttempts() + 1);

            otpRepository.save(registrationOtp);

            throw new BadRequestException(
                    "Invalid OTP. Please try again.");
        }

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            otpRepository.delete(registrationOtp);

            throw new ConflictException(
                    "An account with this email already exists");
        }

        // Create customer user
        User user = new User();

        user.setFullName(registrationOtp.getFullName());
        user.setEmail(registrationOtp.getEmail());
        user.setPasswordHash(registrationOtp.getPasswordHash());
        user.setPhone(registrationOtp.getPhone());
        user.setRole(Role.CUSTOMER);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        // Create customer profile
        Customer customer = new Customer();
        customer.setUser(savedUser);

        customerRepository.save(customer);

        // Delete OTP after successful verification
        otpRepository.delete(registrationOtp);

        // Generate JWT and return response
        return toAuthResponse(savedUser);
    }

    // EXISTING LOGIN FUNCTIONALITY
    public AuthResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return toAuthResponse(user);
    }

    // EXISTING USER PROFILE FUNCTIONALITY
    @Transactional(readOnly = true)
    public UserResponse me(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole());
    }

    // STEP 5A: Send password reset OTP
    @Transactional(noRollbackFor = BadRequestException.class)
    public void sendPasswordResetOtp(ForgotPasswordRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Do not reveal whether an email is registered
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null || !user.isActive()) {
            return;
        }

        PasswordResetOtp existing =
                passwordResetOtpRepository.findByEmail(email).orElse(null);

        // Allow resend only after 60 seconds
        if (existing != null &&
                existing.getCreatedAt().isAfter(
                        LocalDateTime.now().minusSeconds(60))) {

            throw new BadRequestException(
                    "Please wait 60 seconds before requesting another OTP");
        }

        // Generate a 6-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1000000));

        PasswordResetOtp resetOtp =
                existing != null ? existing : new PasswordResetOtp();

        resetOtp.setEmail(email);

        // Store hashed OTP, never plain OTP
        resetOtp.setOtpHash(passwordEncoder.encode(otp));

        // OTP expires after 5 minutes
        resetOtp.setExpiresAt(
                LocalDateTime.now().plusMinutes(5));

        resetOtp.setAttempts(0);
        resetOtp.setCreatedAt(LocalDateTime.now());

        passwordResetOtpRepository.save(resetOtp);

        // Send password reset OTP email
        try {
            emailService.sendPasswordResetOtp(email, otp);
        } catch (Exception ex) {

            passwordResetOtpRepository.delete(resetOtp);

            throw new BadRequestException(
                    "Unable to send password reset OTP. Please check email configuration.");
        }
    }

    // STEP 5B: Verify OTP and reset password
    @Transactional(noRollbackFor = BadRequestException.class)
    public void resetPassword(ResetPasswordRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        PasswordResetOtp resetOtp =
                passwordResetOtpRepository.findByEmail(email)
                        .orElseThrow(() -> new BadRequestException(
                                "Password reset OTP not found. Please request a new OTP."));

        // Check OTP expiry
        if (resetOtp.getExpiresAt().isBefore(LocalDateTime.now())) {

            passwordResetOtpRepository.delete(resetOtp);

            throw new BadRequestException(
                    "OTP expired. Please request a new OTP.");
        }

        // Maximum 5 attempts
        if (resetOtp.getAttempts() >= 5) {

            passwordResetOtpRepository.delete(resetOtp);

            throw new BadRequestException(
                    "Maximum OTP attempts exceeded. Please request a new OTP.");
        }

        // Verify OTP
        if (!passwordEncoder.matches(
                request.otp(),
                resetOtp.getOtpHash())) {

            resetOtp.setAttempts(resetOtp.getAttempts() + 1);

            passwordResetOtpRepository.save(resetOtp);

            throw new BadRequestException(
                    "Invalid OTP. Please try again.");
        }

        // Find customer account
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException(
                        "User account not found."));

        // Save new encoded password
        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword()));

        userRepository.save(user);

        // Delete reset OTP after successful password change
        passwordResetOtpRepository.delete(resetOtp);
    }

    // Generate authentication response
    private AuthResponse toAuthResponse(User user) {

        return new AuthResponse(
                jwtUtil.generateToken(
                        user.getEmail(),
                        user.getRole(),
                        user.getId()),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole());
    }
}
