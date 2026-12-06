package org.example.notification.service.message;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.example.event.UserEventOperation;
import java.util.EnumMap;
import java.util.Map;

/**
 * Шаблоны email-сообщений, задаваемые в конфигурации приложения.
 */
@ConfigurationProperties(prefix = "app.mail")
public class NotificationMessages {

    /** Шаблоны сообщений по кодам операций */
    private Map<UserEventOperation, Message> messages = new EnumMap<>(UserEventOperation.class);

    public Map<UserEventOperation, Message> getMessages() {
        return messages;
    }

    public void setMessages(Map<UserEventOperation, Message> messages) {
        this.messages = messages;
    }
}
