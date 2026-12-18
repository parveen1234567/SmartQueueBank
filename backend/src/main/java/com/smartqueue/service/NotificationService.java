package com.smartqueue.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.ApproachingAlert;
import com.smartqueue.dto.NotificationResponse;
import com.smartqueue.entity.Notification;
import com.smartqueue.entity.NotificationType;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.entity.User;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.NotificationRepository;
import com.smartqueue.repository.TokenRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final TokenRepository tokenRepository;
    private final EmailService emailService;

    @Value("${app.queue.approaching-threshold:3}")
    private int approachingThreshold;

    public NotificationService(NotificationRepository notificationRepository, TokenRepository tokenRepository,
                               EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    /** Stores an in-app notification and sends the matching e-mail (when SMTP is enabled). */
    @Transactional
    public Notification create(User user, Token token, NotificationType type, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setToken(token);
        n.setType(type);
        n.setMessage(message);
        n.setEmailQueued(emailService.isEnabled());
        Notification saved = notificationRepository.save(n);
        emailService.send(user.getEmail(), subjectFor(type, token), "Dear " + user.getFullName() + ",\n\n" + message
                + "\n\nThank you for using Smart Queue.");
        return saved;
    }

    private String subjectFor(NotificationType type, Token token) {
        String number = token == null ? "" : " " + token.getTokenNumber();
        return switch (type) {
            case TOKEN_GENERATED -> "Smart Queue: token" + number + " generated";
            case TURN_APPROACHING -> "Smart Queue: your turn is approaching (token" + number + ")";
            case TOKEN_CALLED -> "Smart Queue: token" + number + " is being called";
            case SYSTEM -> "Smart Queue: update on token" + number;
        };
    }

    /**
     * Looks at the first N waiting tokens of a queue and notifies customers who have not been told yet
     * that their turn is approaching.
     */
    @Transactional
    public List<ApproachingAlert> notifyApproaching(Long branchId, Long serviceId) {
        List<ApproachingAlert> alerts = new ArrayList<>();
        List<Token> waiting = tokenRepository.findByBranchIdAndServiceIdAndBusinessDateAndStatusOrderBySeqAsc(
                branchId, serviceId, java.time.LocalDate.now(), TokenStatus.WAITING);
        int limit = Math.min(approachingThreshold, waiting.size());
        for (int i = 0; i < limit; i++) {
            Token token = waiting.get(i);
            if (token.isApproachNotified()) {
                continue;
            }
            token.setApproachNotified(true);
            tokenRepository.save(token);
            String message = i == 0
                    ? "Token " + token.getTokenNumber() + " is next in line. Please be ready near the counters."
                    : "Token " + token.getTokenNumber() + ": only " + i + " customer(s) ahead of you. Please come to the branch.";
            User user = token.getCustomer().getUser();
            create(user, token, NotificationType.TURN_APPROACHING, message);
            alerts.add(new ApproachingAlert(user.getId(), token.getId(), token.getTokenNumber(), message));
        }
        return alerts;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> myNotifications(String email) {
        return notificationRepository.findTop30ByUserEmailOrderByIdDesc(email).stream().map(this::toResponse).toList();
    }

    @Transactional
    public NotificationResponse markRead(String email, Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!n.getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("This notification belongs to another user");
        }
        n.setReadFlag(true);
        return toResponse(notificationRepository.save(n));
    }

    private NotificationResponse toResponse(Notification n) {
        Token t = n.getToken();
        return new NotificationResponse(n.getId(), n.getType(), n.getMessage(), t == null ? null : t.getId(),
                t == null ? null : t.getTokenNumber(), n.isReadFlag(), n.getCreatedAt());
    }
}
