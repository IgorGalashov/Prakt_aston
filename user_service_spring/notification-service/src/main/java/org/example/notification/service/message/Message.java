package org.example.notification.service.message;

/**
 * Шаблон email-сообщения: тема и текст.
 */
public record Message(String subject, String text) {
}