
package org.example.event;

/**
 * Событие пользователя, передаваемое через Kafka.
 *
 * @param operation операция над пользователем (CREATE, UPDATE или DELETE)
 * @param email     email пользователя
 */
public record UserEvent(
        UserEventOperation operation,
        String email
) {
}
