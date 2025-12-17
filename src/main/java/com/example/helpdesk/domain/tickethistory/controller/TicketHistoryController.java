package com.example.helpdesk.domain.tickethistory.controller;

import com.example.helpdesk.domain.tickethistory.dto.TicketHistoryResponse;
import com.example.helpdesk.domain.tickethistory.service.TicketHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ticket-history")
@RequiredArgsConstructor
@Tag(name = "Ticket History", description = "API for accessing ticket audit log (journal of changes)")
public class TicketHistoryController {

    private final TicketHistoryService ticketHistoryService;

    @GetMapping("/ticket/{ticketId}")
    @Operation(
            summary = "Получить историю изменений конкретного тикета",
            description = """
                    Возвращает полную историю изменений указанного тикета в хронологическом порядке
                    . Включает все изменения статусов, назначений агентов и комментарии.
                    """,
            tags = {"Ticket History"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "История тикета получена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет не найден",
            content = @Content
    )
    public ResponseEntity<List<TicketHistoryResponse>> getTicketHistory(
            @Parameter(description = "ID тикета", example = "5", required = true)
            @PathVariable Integer ticketId) {
        return ResponseEntity.ok(ticketHistoryService.getTicketHistory(ticketId));
    }

    @GetMapping("/user/{userId}")
    @Operation(
            summary = "Получить историю изменений, сделанных пользователем",
            description = """
                    Возвращает все изменения тикетов, которые были сделаны указанным пользователем.
                    Полезно для отслеживания активности конкретного агента или администратора.
                    """,
            tags = {"Ticket History"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "История изменений пользователя получена",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь не найден",
            content = @Content
    )
    public ResponseEntity<List<TicketHistoryResponse>> getHistoryByUser(
            @Parameter(description = "ID пользователя", example = "10", required = true)
            @PathVariable Integer userId) {
        return ResponseEntity.ok(ticketHistoryService.getHistoryByUser(userId));
    }
}

