package org.example.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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

    public void sendUserCreated(String email) {
        sendAfterCommit(UserEventOperation.CREATE, email);
    }

    public void sendUserDeleted(String email) {
        sendAfterCommit(UserEventOperation.DELETE, email);
    }

    private void sendAfterCommit(String operation, String email) {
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

    private void send(String operation, String email) {
        UserEvent event = new UserEvent(operation, email);
        kafkaTemplate.send(topic, email, event);
        log.info("Sent Kafka event: {} ({})", operation, email);
    }
}
