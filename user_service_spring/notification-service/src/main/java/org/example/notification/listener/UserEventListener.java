package org.example.notification.listener;

import org.example.event.UserEvent;
import org.example.notification.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventListener {

    private final EmailService emailService;

    public UserEventListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @KafkaListener(topics = "${app.kafka.topic}")
    public void onUserEvent(UserEvent event) {
        emailService.sendUserEventEmail(event);
    }
}