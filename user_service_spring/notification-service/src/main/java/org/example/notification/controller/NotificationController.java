
package org.example.notification.controller;

import jakarta.validation.Valid;
import org.example.event.UserEvent;
import org.example.event.UserEventOperation;
import org.example.notification.dto.EmailRequestDto;
import org.example.notification.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контроллер для отправки email-уведомлений о событиях пользователя.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final EmailService emailService;

    public NotificationController(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Отправляет письмо по событию пользователя.
     *
     * @param request тип операции (CREATE/UPDATE/DELETE) и email получателя
     * @return сообщение об успешной отправке
     */
    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@Valid @RequestBody EmailRequestDto request) {

        UserEvent event = new UserEvent(
                UserEventOperation.valueOf(request.getOperation()),
                request.getEmail()
        );

        emailService.sendUserEventEmail(event);
        return ResponseEntity.ok("Письмо отправлено на " + request.getEmail());
    }
}