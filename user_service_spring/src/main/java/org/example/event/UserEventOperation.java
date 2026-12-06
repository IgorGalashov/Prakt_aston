
package org.example.event;

/**
 * Тип операции над пользователем.
 */
public enum UserEventOperation {

    /** Создание пользователя */
    CREATE("Создание пользователя"),

    /** Удаление пользователя */
    DELETE("Удаление пользователя");

    private final String description;

    UserEventOperation(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}