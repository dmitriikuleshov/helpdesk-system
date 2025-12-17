package com.example.helpdesk.domain.category.controller;

import com.example.helpdesk.domain.category.dto.CategoryCreateRequest;
import com.example.helpdesk.domain.category.service.CategoryService;
import com.example.helpdesk.domain.category.dto.CategoryUpdateRequest;
import com.example.helpdesk.domain.category.entity.Category;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "API for managing categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(
            summary = "Получить дерево категорий",
            description = """
                    Возвращает полное дерево всех категорий в виде иерархической структуры.
                    """,
            tags = {"Categories"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Дерево категорий успешно получено",
            content = @Content
    )
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getCategoryTree());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить категорию по id",
            description = """
                    Возвращает информацию о конкретной категории по её id.
                    """,
            tags = {"Categories"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Категория найдена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Категория не найдена",
            content = @Content
    )
    public ResponseEntity<Category> getCategoryById(
            @Parameter(description = "ID категории", example = "1", required = true)
            @PathVariable Integer id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @PostMapping
    @Operation(
            summary = "Создать новую категорию",
            description = """
                    Создает новую категорию в системе. Категория может быть корневой (без родителя)
                    или подкатегорией существующей категории.
                    """,
            tags = {"Categories"}
    )
    @ApiResponse(
            responseCode = "201",
            description = "Категория успешно создана",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные, категория с таким названием уже существует, или неверный формат parentCategoryId",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Родительская категория не найдена",
            content = @Content
    )
    public ResponseEntity<Category> createCategory(@Valid @RequestBody CategoryCreateRequest request) {
        Category category = categoryService.createCategory(
                request.getCategoryName(), 
                request.getDescription(), 
                request.getParentCategoryId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(category);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить категорию",
            description = """
                    Обновляет информацию о существующей категории. Можно изменить название,
                    описание или родительскую категорию.
                    """,
            tags = {"Categories"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Категория успешно обновлена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Категория или родительская категория не найдена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные (циклическая зависимость, категория не может быть родителем самой себе)",
            content = @Content
    )
    public ResponseEntity<Category> updateCategory(
            @Parameter(description = "ID категории", example = "1", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody CategoryUpdateRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(
                id, 
                request.getCategoryName(), 
                request.getDescription(), 
                request.getParentCategoryId()
        ));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить категорию",
            description = """
                    Удаляет категорию из системы. При удалении категории все её подкатегории
                    также будут удалены (каскадное удаление).
                    Нельзя удалить категорию, если на неё ссылаются тикеты или статьи.
                    """,
            tags = {"Categories"}
    )
    @ApiResponse(
            responseCode = "204",
            description = "Категория успешно удалена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Категория не найдена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Невозможно удалить категорию (есть связанные тикеты или статьи)",
            content = @Content
    )
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "ID категории", example = "5", required = true)
            @PathVariable Integer id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

}

