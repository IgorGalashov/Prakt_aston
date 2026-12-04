package org.example.notification.service;

import org.example.event.UserEvent;
import org.example.event.UserEventOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String from;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendUserEventEmail(UserEvent event) {
        String subject;
        String text;

        if (UserEventOperation.CREATE.equals(event.operation())) {
            subject = "Аккаунт создан";
            text = "Здравствуйте! Ваш аккаунт " + event.email() + " успешно создан.";
        } else if (UserEventOperation.DELETE.equals(event.operation())) {
            subject = "Аккаунт удалён";
            text = "Ваш аккаунт " + event.email() + " был удалён.";
        } else {
            log.warn("Неизвестная операция: {}", event.operation());
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(event.email());
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
        log.info("Письмо '{}' отправлено на {}", subject, event.email());
    }
}
