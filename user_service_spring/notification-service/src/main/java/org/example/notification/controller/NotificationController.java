package org.example.notification.controller;

import org.example.event.UserEvent;
import org.example.notification.dto.EmailRequestDto;
import org.example.notification.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequestDto request) {
        // Порядок аргументов: сначала operation, потом email — как в record UserEvent
        UserEvent event = new UserEvent(request.getOperation(), request.getEmail());

        emailService.sendUserEventEmail(event);
        return ResponseEntity.ok("Письмо отправлено на " + request.getEmail());
    }
}