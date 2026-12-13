package org.example.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * Конфигурация OpenAPI-документации (springdoc-openapi).
 * <p>
 * Задаёт метаданные API — название, версию и описание, — которые видны
 * на странице Swagger UI. Сами эндпоинты документируются аннотациями
 * {@code @Operation} и {@code @Schema} в контроллерах и DTO, этот класс
 * отвечает только за общую «шапку» документа.
 */
@Configuration
public class OpenApiConfig {
    /**
     * Собирает описание API для генерируемого OpenAPI-документа.
     *
     * @return объект OpenAPI с метаданными сервиса
     */
    @Bean
    public OpenAPI userServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("User Service API")
                        .version("1.0")
                        .description("CRUD API управления пользователями. "
                                + "При создании и удалении пользователя публикуется событие "
                                + "в Kafka (топик user-events)."));
    }
}