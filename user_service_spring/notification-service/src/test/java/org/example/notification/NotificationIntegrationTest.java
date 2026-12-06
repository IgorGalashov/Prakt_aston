package org.example.notification;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.example.event.UserEvent;
import org.example.event.UserEventOperation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.mail.host=localhost",
                "spring.mail.port=3025",
                "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"
        }
)
@EmbeddedKafka(partitions = 1, topics = {"user-events"})
class NotificationIntegrationTest {

    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP);

    @Autowired
    private EmbeddedKafkaBroker broker;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void directApiSendsCreationEmail() throws Exception {
        int beforeCount = greenMail.getReceivedMessages().length;

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/notifications/send",
                Map.of("email", "direct@example.com", "operation", "CREATE"),
                String.class);

        assertEquals(200, response.getStatusCode().value());

        greenMail.waitForIncomingEmail(10_000, beforeCount + 1);
        MimeMessage message = getMessageByIndex(beforeCount);

        assertEquals("direct@example.com",
                ((InternetAddress) message.getAllRecipients()[0]).getAddress());
        assertEquals("Аккаунт создан", message.getSubject());
        assertTrue(message.getContent().toString().contains("успешно создан"));
    }

    @Test
    void kafkaEventSendsDeletionEmail() throws Exception {
        int beforeCount = greenMail.getReceivedMessages().length;

        Map<String, Object> producerProps = KafkaTestUtils.producerProps(broker);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        KafkaTemplate<String, UserEvent> template =
                new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(producerProps));

        template.send("user-events", new UserEvent(UserEventOperation.DELETE, "kafka@example.com"));

        greenMail.waitForIncomingEmail(10_000, beforeCount + 1);
        MimeMessage message = getMessageByIndex(beforeCount);

        assertEquals("kafka@example.com",
                ((InternetAddress) message.getAllRecipients()[0]).getAddress());
        assertEquals("Аккаунт удалён", message.getSubject());
        assertTrue(message.getContent().toString().contains("был удалён"));
    }

    private MimeMessage getMessageByIndex(int index) {
        MimeMessage[] messages = greenMail.getReceivedMessages();
        if (index >= messages.length) {
            throw new AssertionError("Ожидаемое письмо не получено. Всего писем: " + messages.length);
        }
        return messages[index];
    }
}