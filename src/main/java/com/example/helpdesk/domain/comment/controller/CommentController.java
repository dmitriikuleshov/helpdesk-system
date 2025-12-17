package com.example.helpdesk.domain.comment.controller;

import com.example.helpdesk.domain.comment.dto.CommentCreateRequest;
import com.example.helpdesk.domain.comment.dto.CommentResponse;
import com.example.helpdesk.domain.comment.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "API for managing comments")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить комментарий по ID",
            description = """
                    Возвращает информацию о конкретном комментарии по его идентификатору.
                    Включает текст комментария, автора, тикет и флаг внутреннего комментария.
                    """,
            tags = {"Comments"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Комментарий найден",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Комментарий не найден",
            content = @Content
    )
    public ResponseEntity<CommentResponse> getCommentById(
            @Parameter(description = "ID комментария", example = "1", required = true)
            @PathVariable Integer id) {
        return ResponseEntity.ok(commentService.getCommentById(id));
    }

    @PostMapping
    @Operation(
            summary = "Создать новый комментарий",
            description = """
                    Создает новый комментарий к тикету. Комментарий может быть публичным или внутренним.
                    Внутренние комментарии могут создавать только агенты и администраторы.
                    
                    - Тикет должен существовать
                    - Пользователь должен существовать
                    - Если `isInternal = true`, пользователь должен быть агентом или администратором
                    """,
            tags = {"Comments"}
    )
    @ApiResponse(
            responseCode = "201",
            description = "Комментарий успешно создан",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные или нарушение бизнес-правил",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет или пользователь не найдены",
            content = @Content
    )
    public ResponseEntity<CommentResponse> createComment(@Valid @RequestBody CommentCreateRequest request) {
        CommentResponse response = commentService.createComment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить комментарий",
            description = """
                    Обновляет текст существующего комментария. Можно изменить только текст комментария.
                    
                    Можно изменить только текст комментария и флаг внутреннего комментария.
                    """,
            tags = {"Comments"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Комментарий успешно обновлен",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Комментарий не найден",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные",
            content = @Content
    )
    public ResponseEntity<CommentResponse> updateComment(
            @Parameter(description = "ID комментария", example = "1", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody CommentCreateRequest request) {
        return ResponseEntity.ok(commentService.updateComment(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить комментарий",
            description = """
                    Удаляет комментарий из системы. После удаления комментарий больше не будет отображаться 
                    в списке комментариев тикета.
                    """,
            tags = {"Comments"}
    )
    @ApiResponse(
            responseCode = "204",
            description = "Комментарий успешно удален",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Комментарий не найден",
            content = @Content
    )
    public ResponseEntity<Void> deleteComment(
            @Parameter(description = "ID комментария", example = "5", required = true)
            @PathVariable Integer id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ticket/{ticketId}")
    @Operation(
            summary = "Получить комментарии тикета",
            description = """
                    Возвращает все комментарии для указанного тикета (без пагинации).
                    Для больших списков используйте `/api/comments/ticket/{ticketId}/page`.
                    """,
            tags = {"Comments"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Комментарии тикета получены",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет не найден",
            content = @Content
    )
    public ResponseEntity<List<CommentResponse>> getCommentsByTicket(
            @Parameter(description = "ID тикета", example = "1", required = true)
            @PathVariable Integer ticketId) {
        return ResponseEntity.ok(commentService.getCommentsByTicket(ticketId));
    }

    @GetMapping("/ticket/{ticketId}/page")
    @Operation(
            summary = "Получить комментарии тикета (с пагинацией)",
            description = """
                    Возвращает пагинированный список комментариев для указанного тикета.
                    Рекомендуется использовать для тикетов с большим количеством комментариев.
                    """,
            tags = {"Comments"}
    )
    @Parameter(in = ParameterIn.QUERY, name = "page",
            description = "Номер страницы (начинается с 0)",
            schema = @Schema(type = "integer", defaultValue = "0"))
    @Parameter(in = ParameterIn.QUERY, name = "size",
            description = "Размер страницы",
            schema = @Schema(type = "integer", defaultValue = "20"))
    @ApiResponse(
            responseCode = "200",
            description = "Комментарии тикета получены",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет не найден",
            content = @Content
    )
    public ResponseEntity<Page<CommentResponse>> getCommentsByTicketPaginated(
            @Parameter(description = "ID тикета", example = "1", required = true)
            @PathVariable Integer ticketId,
            @Parameter(hidden = true)
            @PageableDefault(size = 20) Pageable pageable) {

        Pageable unsortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        return ResponseEntity.ok(commentService.getCommentsByTicket(ticketId, unsortedPageable));
    }

}
