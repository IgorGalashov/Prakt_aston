package org.example.notification.service;

import org.example.event.UserEvent;

/**
 * Сервис отправки email-уведомлений о событиях пользователя.
 */
public interface EmailService {

    /**
     * Отправляет email-уведомление по событию пользователя.
     *
     * @param event событие пользователя (операция и email)
     */
    void sendUserEventEmail(UserEvent event);
}
