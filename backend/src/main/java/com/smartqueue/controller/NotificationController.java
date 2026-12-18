package com.smartqueue.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.NotificationResponse;
import com.smartqueue.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/my")
    public List<NotificationResponse> my(Principal principal) {
        return notificationService.myNotifications(principal.getName());
    }

    @PutMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id, Principal principal) {
        return notificationService.markRead(principal.getName(), id);
    }
}
