package com.example.helpdesk.domain.views.categoryticketstats.controller;

import com.example.helpdesk.domain.views.categoryticketstats.entity.CategoryTicketStats;
import com.example.helpdesk.domain.views.categoryticketstats.service.CategoryTicketStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category-stats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Category Statistics", description = "API for viewing ticket statistics by category")
public class CategoryTicketStatsController {

    private final CategoryTicketStatsService service;

    @GetMapping
    @Operation(
            summary = "Получить статистику по всем категориям",
            description = """
                    Возвращает статистику по всем категориям тикетов в системе.
                    """,
            tags = {"Category Statistics"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Статистика успешно получена",
            content = @Content
    )
    public ResponseEntity<List<CategoryTicketStats>> getAllCategoryStats() {
        return ResponseEntity.ok(service.getAllCategoryStats());
    }

    @GetMapping("/{categoryId}")
    @Operation(
            summary = "Получить статистику категории по ID",
            description = """
                    Возвращает детальную статистику по конкретной категории тикетов.
                    Включает информацию о количестве тикетов в различных статусах
                    и общую нагрузку на категорию.
                    """,
            tags = {"Category Statistics"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Статистика категории успешно получена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Категория не найдена",
            content = @Content
    )
    public ResponseEntity<CategoryTicketStats> getCategoryStatsById(
            @Parameter(description = "ID категории", example = "1", required = true)
            @PathVariable Long categoryId) {
        return service.getCategoryStatsById(categoryId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/high-open")
    @Operation(
            summary = "Получить категории с большим количеством открытых тикетов",
            description = """
                    Возвращает список категорий, у которых количество открытых тикетов
                    превышает указанный порог. Полезно для определения проблемных направлений 
                    и приоритизации работы.
                    
                    - По умолчанию порог равен 10 тикетам
                    """,
            tags = {"Category Statistics"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список категорий успешно получен",
            content = @Content
    )
    public ResponseEntity<List<CategoryTicketStats>> getCategoriesWithHighOpenTickets(
            @Parameter(description = "Пороговое значение открытых тикетов", example = "10")
            @RequestParam(defaultValue = "10") Long threshold) {
        return ResponseEntity.ok(service.getCategoriesWithHighOpenTickets(threshold));
    }

    @GetMapping("/search")
    @Operation(
            summary = "Поиск статистики по имени категории",
            description = """
                    Выполняет поиск категорий по имени (частичное совпадение) 
                    и возвращает статистику для найденных категорий.
                    Регистр символов не учитывается.
                    """,
            tags = {"Category Statistics"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Результаты поиска успешно получены",
            content = @Content
    )
    public ResponseEntity<List<CategoryTicketStats>> searchByCategoryName(
            @Parameter(description = "Имя категории для поиска", example = "Technical", required = true)
            @RequestParam String name) {
        return ResponseEntity.ok(service.searchByCategoryName(name));
    }

    @GetMapping("/top-busy")
    @Operation(
            summary = "Получить топ самых загруженных категорий",
            description = """
                    Возвращает список категорий с наибольшим количеством открытых тикетов.
                    Используется для анализа нагрузки и выявления наиболее востребованных 
                    направлений поддержки.
                    
                    - По умолчанию возвращается топ-10 категорий
                    - Сортировка по убыванию количества открытых тикетов
                    """,
            tags = {"Category Statistics"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список самых загруженных категорий получен",
            content = @Content
    )
    public ResponseEntity<List<CategoryTicketStats>> getTopBusyCategories(
            @Parameter(description = "Количество категорий в результате", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(service.getTopBusyCategories(limit));
    }

    @GetMapping("/count")
    @Operation(
            summary = "Получить общее количество категорий",
            description = """
                    Возвращает общее количество категорий тикетов в системе.
                    Используется для статистики и аналитики.
                    """,
            tags = {"Category Statistics"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Количество категорий успешно получено",
            content = @Content
    )
    public ResponseEntity<Long> getTotalCategoriesCount() {
        return ResponseEntity.ok(service.getTotalCategoriesCount());
    }
}
