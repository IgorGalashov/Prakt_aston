
package org.example.event;

/**
 * Операции над пользователем, используемые в событиях Kafka.
 */
public enum UserEventOperation {

    /** Создание пользователя */
    CREATE("Создание пользователя"),

    /** Удаление пользователя */
    DELETE("Удаление пользователя");

    /** Человекочитаемое описание операции */
    private final String description;

    UserEventOperation(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}