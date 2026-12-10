package com.donkan.sisvetclinic.modules.notification.infrastructure.input.rest;

import com.donkan.sisvetclinic.modules.notification.service.dto.request.NotificationRequest;
import com.donkan.sisvetclinic.modules.notification.service.dto.response.NotificationResult;
import com.donkan.sisvetclinic.modules.notification.service.port.in.NotificationUseCase;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST input adapter exposing the notification use case to peer microservices and Gateway clients.
 */
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationUseCase notifications;

    public NotificationController(NotificationUseCase notifications) {
        this.notifications = notifications;
    }

    @PostMapping("/send")
    public NotificationResult send(@RequestBody NotificationRequest request) {
        return notifications.sendNotification(request);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "sisvet-ms-notification", "status", "UP");
    }
}
