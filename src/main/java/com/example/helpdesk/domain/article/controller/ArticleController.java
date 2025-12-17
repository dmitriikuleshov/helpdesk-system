package com.example.helpdesk.domain.article.controller;

import com.example.helpdesk.domain.article.dto.ArticleCreateRequest;
import com.example.helpdesk.domain.article.dto.ArticleResponse;
import com.example.helpdesk.domain.article.service.ArticleService;
import com.example.helpdesk.domain.article.dto.ArticleUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Tag(name = "Articles", description = "API for managing articles")
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    @Operation(
            summary = "Получить все статьи",
            description = """
                    Возвращает пагинированный список всех статей базы знаний (включая неопубликованные).
                    Для получения только опубликованных статей `/api/articles/published`.
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список статей успешно получен",
            content = @Content
    )
    public ResponseEntity<Page<ArticleResponse>> getAllArticles(
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(articleService.getAllArticles(pageable));
    }

    @GetMapping("/published")
    @Operation(
            summary = "Получить опубликованные статьи",
            description = """
                    Возвращает только опубликованные статьи базы знаний, доступные для просмотра пользователями.
                    Неопубликованные статьи (черновики) не включаются в результат.
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Опубликованные статьи получены",
            content = @Content
    )
    public ResponseEntity<Page<ArticleResponse>> getPublishedArticles(
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(articleService.getPublishedArticles(pageable));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить статью по ID",
            description = """
                    Возвращает полную информацию о статье базы знаний по её id.
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Статья найдена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Статья не найдена",
            content = @Content
    )
    public ResponseEntity<ArticleResponse> getArticleById(
            @Parameter(description = "ID статьи", example = "1", required = true)
            @PathVariable Integer id) {
        return ResponseEntity.ok(articleService.getArticleById(id));
    }

    @PostMapping
    @Operation(
            summary = "Создать новую статью",
            description = """
                    Создает новую статью базы знаний. Автор статьи должен быть агентом или администратором.
                    Статья может быть связана с одной или несколькими категориями.
                    
                    - Автор (`authorId`) должен существовать и иметь роль agent или admin
                    - Категории (если указаны) должны существовать
                    
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "201",
            description = "Статья успешно создана",
            content = @Content(schema = @Schema(implementation = ArticleResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Автор или категория не найдены",
            content = @Content
    )
    public ResponseEntity<ArticleResponse> createArticle(@Valid @RequestBody ArticleCreateRequest request) {
        ArticleResponse response = articleService.createArticle(
                request.getTitle(), 
                request.getContent(), 
                request.getAuthorId(), 
                request.getIsPublished(), 
                request.getCategoryIds()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить статью",
            description = """
                    Обновляет информацию о существующей статье. Можно изменить заголовок, содержание, 
                    статус публикации и связанные категории.
                    
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Статья успешно обновлена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Статья не найдена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные",
            content = @Content
    )
    public ResponseEntity<ArticleResponse> updateArticle(
            @Parameter(description = "ID статьи", example = "1", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody ArticleUpdateRequest request) {
        return ResponseEntity.ok(articleService.updateArticle(
                id, 
                request.getTitle(), 
                request.getContent(), 
                request.getIsPublished(), 
                request.getCategoryIds()
        ));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить статью",
            description = """
                    Удаляет статью из базы знаний. Все связи статьи с категориями также удаляются.
                    
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "204",
            description = "Статья успешно удалена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Статья не найдена",
            content = @Content
    )
    public ResponseEntity<Void> deleteArticle(
            @Parameter(description = "ID статьи", example = "5", required = true)
            @PathVariable Integer id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/view")
    @Operation(
            summary = "Увеличить счетчик просмотров",
            description = """
                    Увеличивает счетчик просмотров статьи на 1. Используется для отслеживания 
                    популярности статей базы знаний.
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Счетчик просмотров увеличен",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Статья не найдена",
            content = @Content
    )
    public ResponseEntity<ArticleResponse> incrementViewCount(
            @Parameter(description = "ID статьи", example = "1", required = true)
            @PathVariable Integer id) {
        return ResponseEntity.ok(articleService.incrementViewCount(id));
    }

    @GetMapping("/search")
    @Operation(
            summary = "Поиск статей",
            description = """
                    Выполняет поиск статей по заголовку или содержанию. Поиск не чувствителен к регистру.
                    Возвращает только опубликованные статьи.
                    """,
            tags = {"Articles"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Поиск выполнен",
            content = @Content
    )
    public ResponseEntity<Page<ArticleResponse>> searchArticles(
            @Parameter(description = "Поисковый запрос", example = "password", required = true)
            @RequestParam String q,
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(articleService.searchArticles(q, pageable));
    }
}

