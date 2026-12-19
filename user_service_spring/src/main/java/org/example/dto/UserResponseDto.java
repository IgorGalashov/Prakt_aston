package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
/**
 * DTO ответа с данными пользователя.
 * <p>
 * Неизменяемый record: заполняется один раз в сервисном слое из сущности
 * и отдаётся наружу без геттеров-сеттеров. Jackson сериализует поля record'а
 * напрямую, поэтому контракт API полностью описан составом его компонентов.
 * Сущность JPA наружу не отдаём: скрытая структура БД не должна диктовать
 * контракт API, а ленивые связи Hibernate порождают ошибки сериализации.
 *
 * @param id       идентификатор пользователя, генерируется БД
 * @param name     имя пользователя
 * @param email    электронная почта
 * @param age      возраст (может быть null, если не указан)
 * @param createAt момент создания записи
 */
@Schema(description = "Пользователь в ответе API")
public record UserResponseDto(
        @Schema(description = "Идентификатор пользователя", example = "1")
        Long id,

        @Schema(description = "Имя пользователя", example = "Иван Иванов")
        String name,

        @Schema(description = "Электронная почта", example = "ivan@example.com")
        String email,

        @Schema(description = "Возраст", example = "30")
        Integer age,

        @Schema(description = "Дата и время создания записи")
        LocalDateTime createAt
) {}
