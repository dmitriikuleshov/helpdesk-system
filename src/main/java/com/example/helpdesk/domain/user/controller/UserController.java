package com.example.helpdesk.domain.user.controller;

import com.example.helpdesk.domain.comment.repository.CommentRepository;
import com.example.helpdesk.domain.user.service.UserService;
import com.example.helpdesk.domain.user.dto.UserCreateRequest;
import com.example.helpdesk.domain.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "API for managing users")
public class UserController {

    private final UserService userService;
    private final CommentRepository commentRepository;


    @GetMapping("/{id}")
    @Operation(
            summary = "Получить пользователя по ID",
            description = """
                    Возвращает информацию о конкретном пользователе по его идентификатору.
                    Включает роль, контактную информацию и статус активности.
                    """,
            tags = {"Users"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Пользователь найден",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь не найден",
            content = @Content
    )
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID пользователя", example = "1", required = true)
            @PathVariable Integer id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/email/{email}")
    @Operation(
            summary = "Получить пользователя по email",
            description = """
                    Возвращает информацию о пользователе по его email адресу.
                    Email должен быть уникальным в системе.
                    """,
            tags = {"Users"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Пользователь найден",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь не найден",
            content = @Content
    )
    public ResponseEntity<UserResponse> getUserByEmail(
            @Parameter(description = "Email пользователя", example = "customer@example.com", required = true)
            @PathVariable String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @PostMapping
    @Operation(
            summary = "Создать нового пользователя",
            description = """
                    Создает нового пользователя в системе. Пользователь должен иметь одну из ролей:
                    customer, agent или admin.
                    """,
            tags = {"Users"}
    )
    @ApiResponse(
            responseCode = "201",
            description = "Пользователь успешно создан",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные или email уже существует",
            content = @Content
    )
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить пользователя",
            description = """
                    Обновляет информацию о существующем пользователе. Можно изменить контактную информацию 
                    и статус активности.
                    Роль пользователя изменить нельзя.
                    """,
            tags = {"Users"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Пользователь успешно обновлен",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь не найден",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные",
            content = @Content
    )
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID пользователя", example = "1", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить пользователя",
            description = """
                    Удаляет пользователя из системы. При удалении пользователя все связанные тикеты
                    и комментарии удаляются.
                    ```
                    """,
            tags = {"Users"}
    )
    @ApiResponse(
            responseCode = "204",
            description = "Пользователь успешно удален",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь не найден",
            content = @Content
    )
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя", example = "5", required = true)
            @PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stuff/{roleName}")
    @Operation(
            summary = "Получить пользователей по роли",
            description = """
                    Возвращает список всех пользователей с указанной ролью.
                    """,
            tags = {"Users"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Пользователи получены",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверное название роли",
            content = @Content
    )
    public ResponseEntity<List<UserResponse>> getUsersByRole(
            @Parameter(description = "Название роли", example = "agent", required = true,
                      schema = @Schema(allowableValues = {"agent", "admin"}))
            @PathVariable String roleName) {
        return ResponseEntity.ok(userService.getUsersByRole(roleName));
    }

}

