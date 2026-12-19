package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.dto.UserRequestDto;
import org.example.dto.UserResponseDto;
import org.example.service.UserService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
/**
 * REST-контроллер для управления пользователями.
 * <p>
 * Каждый ответ обёрнут в HATEOAS-модель: клиент ориентируется по именам
 * связей (rel), а не по захардкоженным URL. Документация генерируется
 * через springdoc-openapi и доступна на /swagger-ui.html.
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Управление пользователями и их событиями")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Создать пользователя",
            description = "Создаёт пользователя в БД и публикует событие CREATE в Kafka "
                    + "(топик user-events) для notification-service.")
    public ResponseEntity<EntityModel<UserResponseDto>> createUser(
            @Valid @RequestBody UserRequestDto request) {
        UserResponseDto created = userService.createUser(request);
        return ResponseEntity
                .created(linkTo(methodOn(UserController.class).getUserById(created.id())).toUri())
                .body(EntityModel.of(created,
                        linkTo(methodOn(UserController.class).getUserById(created.id())).withSelfRel(),
                        linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users")));
    }
    /**
     * Возвращает пользователя по ID со ссылками на self, all-users, update и delete.
     *
     * @param id идентификатор пользователя
     * @return модель пользователя со ссылками
     */
    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID",
            description = "Возвращает пользователя. Если не найден — 404 Not Found.")
    public EntityModel<UserResponseDto> getUserById(@PathVariable Long id) {
        UserResponseDto dto = userService.getUserById(id);
        return EntityModel.of(dto,
                linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).updateUser(id, null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete"));
    }
    /**
     * Возвращает всех пользователей в виде коллекции HATEOAS-моделей.
     *
     * @return коллекция пользователей со ссылками self на уровне коллекции
     */
    @GetMapping
    @Operation(summary = "Получить всех пользователей",
            description = "Возвращает список всех пользователей с HATEOAS-ссылками.")
    public CollectionModel<EntityModel<UserResponseDto>> getAllUsers() {
        List<EntityModel<UserResponseDto>> users = userService.getAllUsers().stream()
                .map(dto -> EntityModel.of(dto,
                        linkTo(methodOn(UserController.class).getUserById(dto.id())).withSelfRel(),
                        linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users")))
                .toList();

        return CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create"));
    }
    /**
     * Обновляет пользователя целиком (PUT).
     *
     * @param id      идентификатор пользователя
     * @param request новые данные
     * @return модель обновлённого пользователя
     */
    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя",
            description = "Обновляет данные пользователя и публикует событие UPDATE в Kafka. "
                    + "Если не найден — 404 Not Found.")
    public EntityModel<UserResponseDto> updateUser(@PathVariable Long id,
                                                   @Valid @RequestBody UserRequestDto request) {
        UserResponseDto updated = userService.updateUser(id, request);
        return EntityModel.of(updated,
                linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"));
    }
    /**
     * Удаляет пользователя.
     *
     * @param id идентификатор пользователя
     * @return 204 No Content — тело отсутствует по конвенции HTTP
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя",
            description = "Удаляет пользователя и публикует событие DELETE в Kafka. "
                    + "Если не найден — 404 Not Found.")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}