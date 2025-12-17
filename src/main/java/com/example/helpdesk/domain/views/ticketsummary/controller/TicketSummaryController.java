package com.example.helpdesk.domain.views.ticketsummary.controller;

import com.example.helpdesk.domain.views.ticketsummary.entity.TicketSummary;
import com.example.helpdesk.domain.views.ticketsummary.service.TicketSummaryService;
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
@RequestMapping("/api/ticket-summary")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Ticket Summary", description = "API for detailed information about tickets")
public class TicketSummaryController {

    private final TicketSummaryService service;

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить подробную информацию о тикете",
            description = """
                    Возвращает детальную сводку по тикету, включая информацию о клиенте, 
                    назначенном агенте, статусе, приоритете и другие метаданные.
                    Данные берутся из представления базы данных для оптимизированного доступа.
                    """,
            tags = {"Ticket Summary"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Информация о тикете успешно получена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет не найден",
            content = @Content
    )
    public ResponseEntity<TicketSummary> getTicketById(
            @Parameter(description = "ID тикета", example = "1", required = true)
            @PathVariable Long id) {
        return service.getTicketById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search/customer")
    @Operation(
            summary = "Поиск тикетов по email клиента",
            description = """
                    Возвращает список всех тикетов, связанных с указанным email клиента.
                    Полезно для получения истории обращений конкретного пользователя.
                    """,
            tags = {"Ticket Summary"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список тикетов успешно получен",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Некорректный формат email",
            content = @Content
    )
    public ResponseEntity<List<TicketSummary>> searchByCustomerEmail(
            @Parameter(description = "Email клиента для поиска", example = "customer@example.com", required = true)
            @RequestParam String email) {
        return ResponseEntity.ok(service.searchByCustomerEmail(email));
    }
}
