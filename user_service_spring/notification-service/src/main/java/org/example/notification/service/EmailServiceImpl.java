package org.example.notification.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.example.event.UserEvent;
import org.example.notification.service.message.Message;
import org.example.notification.service.message.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final MessageService messageService;
    private final String from;

    public EmailServiceImpl(JavaMailSender mailSender, MessageService messageService, @Value("${app.mail.from}")  String from) {
        this.mailSender = mailSender;
        this.messageService = messageService;
        this.from = from;
    }

    @Override
    public void sendUserEventEmail(UserEvent event) {
        Message message = messageService.getMessage(event.operation());

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(from);
            helper.setTo(event.email());
            helper.setSubject(message.subject());
            helper.setText(message.text(), false);

            mailSender.send(mimeMessage);
            log.info("Письмо '{}' отправлено на {}", message.subject(), event.email());
        } catch (MessagingException e) {
            throw new IllegalStateException("Не удалось отправить письмо на " + event.email(), e);
        }
    }
}