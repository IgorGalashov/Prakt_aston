package org.example.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Отправляет события о создании и удалении пользователей в Kafka.
 * <p>
 * Сообщение отправляется только после фиксации транзакции: если метод вызван
 * внутри {@code @Transactional}, событие уходит в afterCommit-колбэке, иначе — сразу.
 * Ключом сообщения служит email пользователя, что гарантирует порядок доставки
 * событий одного пользователя внутри его партиции.
 */
@Component
public class UserEventProducer {

    private static final Logger log = LoggerFactory.getLogger(UserEventProducer.class);

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private final String topic;

    public UserEventProducer(KafkaTemplate<String, UserEvent> kafkaTemplate,
                             @Value("${app.kafka.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
     * Отправляет событие о создании пользователя в Kafka после фиксации транзакции.
     *
     * @param email email созданного пользователя
     */
    public void sendUserCreated(String email) {
        sendAfterCommit(UserEventOperation.CREATE, email);
    }

    /**
     * Отправляет событие об удалении пользователя в Kafka после фиксации транзакции.
     *
     * @param email email удалённого пользователя
     */
    public void sendUserDeleted(String email) {
        sendAfterCommit(UserEventOperation.DELETE, email);
    }

    /**
     * Планирует отправку события: внутри активной транзакции регистрирует
     * afterCommit-синхронизацию, вне транзакции отправляет сообщение сразу.
     *
     * @param operation тип операции (CREATE или DELETE)
     * @param email     email пользователя
     */
    private void sendAfterCommit(UserEventOperation operation, String email) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(operation, email);
                }
            });
        } else {
            // вызов вне транзакции — отправляем сразу
            send(operation, email);
        }
    }

    /**
     * Формирует событие и отправляет его в топик {@code app.kafka.topic}.
     *
     * @param operation тип операции (CREATE или DELETE)
     * @param email     email пользователя (используется как ключ сообщения)
     */
    private void send(UserEventOperation operation, String email) {
        UserEvent event = new UserEvent(operation, email);
        kafkaTemplate.send(topic, email, event);
        log.info("Sent Kafka event: {} ({})", operation, email);
    }
}