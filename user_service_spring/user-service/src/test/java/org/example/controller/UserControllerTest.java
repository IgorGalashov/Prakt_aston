package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.UserRequestDto;
import org.example.dto.UserResponseDto;
import org.example.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    @DisplayName("POST /api/users: создает пользователя и возвращает 201 Created с DTO")
    void createUser_validRequest_shouldReturn201AndDto() throws Exception {
        UserRequestDto requestDto = new UserRequestDto("Алексей Петров", "alex@example.com", 35);
        UserResponseDto response = new UserResponseDto(1L, "Алексей Петров", "alex@example.com", 35, LocalDateTime.now());
        when(userService.createUser(any(UserRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Алексей Петров"))
                .andExpect(jsonPath("$.email").value("alex@example.com"))
                .andExpect(jsonPath("$.age").value(35));
    }

    @Test
    @DisplayName("GET /api/users/{id}: возвращает 200 OK и данные пользователя")
    void getUserById_existingId_shouldReturn200AndDto() throws Exception {
        UserResponseDto response = new UserResponseDto(1L, "Анна", "anna@example.com", 25, LocalDateTime.now());
        when(userService.getUserById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Анна"))
                .andExpect(jsonPath("$.email").value("anna@example.com"));
    }

    @Test
    @DisplayName("GET /api/users/{id}: возвращает 404 Not Found, если пользователь не найден")
    void getUserById_notFound_shouldReturn404() throws Exception {
        when(userService.getUserById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        mockMvc.perform(get("/api/users/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/users: возвращает 200 OK и HAL-коллекцию пользователей")
    void getAllUsers_shouldReturn200AndList() throws Exception {
        List<UserResponseDto> users = List.of(
                new UserResponseDto(1L, "Алексей", "alex@example.com", 30, LocalDateTime.now()),
                new UserResponseDto(2L, "Елена", "elena@example.com", 27, LocalDateTime.now())
        );
        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.userResponseDtoList.length()").value(2))
                .andExpect(jsonPath("$._embedded.userResponseDtoList[0].name").value("Алексей"))
                .andExpect(jsonPath("$._embedded.userResponseDtoList[1].name").value("Елена"))
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @DisplayName("PUT /api/users/{id}: обновляет пользователя и возвращает 200 OK")
    void updateUser_validRequest_shouldReturn200AndUpdatedDto() throws Exception {
        UserRequestDto request = new UserRequestDto("Новое Имя", "new@example.com", 31);
        UserResponseDto response = new UserResponseDto(1L, "Новое Имя", "new@example.com", 31, LocalDateTime.now());

        when(userService.updateUser(eq(1L), any(UserRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Новое Имя"))
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.age").value(31));
    }

    @Test
    @DisplayName("DELETE /api/users/{id}: удаляет пользователя и возвращает 204 No Content")
    void deleteUser_existingId_shouldReturn204() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    @DisplayName("POST /api/users: возвращает 400 Bad Request при невалидных данных (@Valid)")
    void createUser_invalidRequest_shouldReturn400() throws Exception {
        UserRequestDto invalidRequest = new UserRequestDto("", "not-an-email", -5);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any());
    }
}