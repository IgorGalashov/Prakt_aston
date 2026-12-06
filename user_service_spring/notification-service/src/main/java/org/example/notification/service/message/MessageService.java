
package org.example.notification.service.message;

import org.example.event.UserEventOperation;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Сервис получения шаблонов email-сообщений по коду операции.
 * Тексты задаются в конфигурации приложения (application.yml).
 */
@Service
public class MessageService {

    private final Map<UserEventOperation, Message> templates;

    public MessageService(NotificationMessages messages) {
        this.templates = messages.getMessages();
    }

    /**
     * Возвращает шаблон сообщения для операции.
     *
     * @param operation код операции (CREATE/UPDATE/DELETE)
     * @return шаблон сообщения
     * @throws IllegalArgumentException если шаблон не задан в конфигурации
     */
    public Message getMessage(UserEventOperation operation) {
        Message template = templates.get(operation);
        if (template == null) {
            throw new IllegalArgumentException("Не задан шаблон сообщения для операции " + operation);
        }
        return template;
    }
}