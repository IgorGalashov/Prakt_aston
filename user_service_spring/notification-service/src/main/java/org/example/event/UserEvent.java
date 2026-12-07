
package org.example.event;

/**
 * Событие пользователя, передаваемое через Kafka.
 *
 * @param operation операция над пользователем (CREATE или DELETE)
 * @param email     email пользователя
 */
public record UserEvent(
        UserEventOperation operation,
        String email
) {
}
