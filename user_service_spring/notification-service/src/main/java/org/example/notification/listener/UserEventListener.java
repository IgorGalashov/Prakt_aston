package org.example.notification.listener;

import org.example.event.UserEvent;
import org.example.notification.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka-слушатель событий о пользователях.
 * <p>
 * Принимает сообщения из топика, заданного свойством {@code app.kafka.topic},
 * и передаёт каждое событие в {@link EmailService}
 * для отправки соответствующего email-уведомления.
 * <p>
 * События публикуются сервисом пользователей после фиксации транзакции
 * (создание, обновление или удаление аккаунта).
 */
@Component
public class UserEventListener {

    private final EmailService emailService;

    /**
     * Создаёт слушатель с указанным сервисом отправки email.
     *
     * @param emailService сервис отправки email-уведомлений
     */
    public UserEventListener(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Обрабатывает событие о пользователе, полученное из Kafka.
     * <p>
     * По коду операции из события выбирается шаблон письма
     * ({@code CREATE}, {@code UPDATE} или {@code DELETE})
     * и отправляется на адрес получателя.
     *
     * @param event событие о пользователе с кодом операции и email-адресом
     */
    @KafkaListener(topics = "${app.kafka.topic}")
    public void onUserEvent(UserEvent event) {
        emailService.sendUserEventEmail(event);
    }
}