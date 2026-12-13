package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
/**
 * DTO входящего запроса на создание или обновление пользователя.
 * <p>
 * Содержит только поля, которые клиенту разрешено задавать: id и дату
 * создания сервер генерирует сам и наружу на вход не принимает.
 * Валидация выполняется аннотациями Jakarta Bean Validation: контроллер
 * помечен {@code @Valid}, поэтому нарушение ограничений даёт 400 Bad Request
 * до входа в сервисный слой. Сообщения на русском — они попадают и в тело
 * ответа с ошибкой, и в Swagger UI.
 *
 * @param name  имя пользователя (не пустое, пробелы в начале и конце обрезаются в сервисе)
 * @param email электронная почта (не пустая, формат проверяется @Email)
 * @param age   возраст (от 0 до 150 включительно; null допустим)
 */
@Schema(description = "Данные для создания или обновления пользователя")
public record UserRequestDto(

        @Schema(description = "Имя пользователя", example = "Иван Иванов")
        @NotBlank(message = "Имя не может быть пустым")
        String name,

        @Schema(description = "Электронная почта", example = "ivan@example.com")
        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный формат email")
        String email,

        @Schema(description = "Возраст", example = "30")
        @Min(value = 0, message = "Возраст не может быть отрицательным")
        @Max(value = 150, message = "Возраст не может превышать 150 лет")
        Integer age
) {}
