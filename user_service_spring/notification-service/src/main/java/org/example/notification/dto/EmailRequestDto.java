package org.example.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO для запроса на отправку email-уведомления.
 * <p>
 * Содержит адрес получателя и код операции, по которому
 * из {@link org.example.notification.service.message.MessageService}
 * выбирается шаблон письма.
 * <p>
 * Валидация полей выполняется на контроллере аннотацией
 * {@code @Valid} в параметре метода.
 */
public class EmailRequestDto {

    /**
     * Код операции (CREATE, UPDATE, DELETE), определяющий шаблон письма.
     */
    @NotBlank(message = "Поле operation не должно быть пустым")
    @Pattern(regexp = "^(CREATE|UPDATE)$",
            message = "operation должен быть CREATE, UPDATE или DELETE")
    private String operation;

    /**
     * Email-адрес получателя уведомления.
     */
    @NotBlank(message = "Поле email не должно быть пустым")
    @Email(message = "Некорректный формат email")
    private String email;

    /**
     * Возвращает код операции.
     *
     * @return код операции (CREATE, UPDATE, DELETE)
     */
    public String getOperation() {
        return operation;
    }

    /**
     * Устанавливает код операции.
     *
     * @param operation код операции (CREATE, UPDATE, DELETE)
     */
    public void setOperation(String operation) {
        this.operation = operation;
    }

    /**
     * Возвращает email-адрес получателя.
     *
     * @return email-адрес получателя
     */
    public String getEmail() {
        return email;
    }

    /**
     * Устанавливает email-адрес получателя.
     *
     * @param email email-адрес получателя
     */
    public void setEmail(String email) {
        this.email = email;
    }
}