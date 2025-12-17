package com.example.helpdesk.domain.ticket.controller;

import com.example.helpdesk.domain.ticket.dto.TicketCreateRequest;
import com.example.helpdesk.domain.ticket.dto.TicketStatusChangeRequest;
import com.example.helpdesk.domain.ticket.dto.TicketUpdateRequest;
import com.example.helpdesk.domain.ticket.dto.TicketResponse;
import com.example.helpdesk.domain.ticket.service.TicketService;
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
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "API for managing tickets")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    @Operation(
            summary = "Получить все тикеты",
            description = """
                    Возвращает пагинированный список всех тикетов в системе.
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список тикетов успешно получен",
            content = @Content
    )
    public ResponseEntity<Page<TicketResponse>> getAllTickets(
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ticketService.getAllTickets(pageable));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить тикет по ID",
            description = """
                    Возвращает информацию о конкретном тикете по его id.
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Тикет найден",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет не найден",
            content = @Content
    )
    public ResponseEntity<TicketResponse> getTicketById(
            @Parameter(description = "ID тикета", example = "1", required = true)
            @PathVariable Integer id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @PostMapping
    @Operation(
            summary = "Создать новый тикет",
            description = """
                    Создает новый тикет в системе с автоматической записью в историю изменений.
                    
                    Клиенты создают тикеты БЕЗ указания агента. Агент назначается позже
                    администратором или агентом через `/api/tickets/{id}/assign-agent`.
                    
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "201",
            description = "Тикет успешно создан",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные или ошибка валидации",
            content = @Content
    )
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody TicketCreateRequest request) {
        TicketResponse response = ticketService.createTicket(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить тикет",
            description = """
                    Обновляет информацию о существующем тикете. Все поля опциональны - обновляются только указанные поля.
                    Этот эндпоинт используется для обновления темы, описания, категории или приоритета
                    Для изменения статуса используйте `/api/tickets/{id}/status` (создает запись в истории)
                    Для назначения агента используйте `/api/tickets/{id}/assign-agent` (создает запись в истории)
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Тикет успешно обновлен",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет не найден",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные",
            content = @Content
    )
    public ResponseEntity<TicketResponse> updateTicket(
            @Parameter(description = "ID тикета", example = "1", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody TicketUpdateRequest request) {
        return ResponseEntity.ok(ticketService.updateTicket(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Удалить тикет",
            description = """
                    Удаляет тикет из системы. При удалении тикета все связанные комментарии и записи
                    истории также удаляются (каскадное удаление).
  
                    Удаление тикета - необратимая операция. Рекомендуется использовать
                    изменение статуса на 'closed' вместо удаления.
                    
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "204",
            description = "Тикет успешно удален",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет не найден",
            content = @Content
    )
    public ResponseEntity<Void> deleteTicket(
            @Parameter(description = "ID тикета", example = "5", required = true)
            @PathVariable Integer id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/status")
    @Operation(
            summary = "Изменить статус тикета",
            description = """
                    Изменяет статус тикета и автоматически создает запись в истории изменений.
                    
                    - Нельзя перевести закрытый тикет (closed) обратно в открытые статусы.
                    - Только агенты и администраторы могут изменять статусы.
                    - Агент может изменять статус только своих тикетов.
                    
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Статус успешно изменен",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверное изменение статуса (например, попытка открыть закрытый тикет)",
            content = @Content
    )
    public ResponseEntity<TicketResponse> changeTicketStatus(
            @Parameter(description = "ID тикета", example = "1", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody TicketStatusChangeRequest request) {
        return ResponseEntity.ok(ticketService.changeTicketStatus(id, request));
    }

    @GetMapping("/search")
    @Operation(
            summary = "Поиск тикетов",
            description = """
                    Выполняет поиск тикетов по теме (subject) или описанию (description).
                    Поиск не чувствителен к регистру.
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Поиск выполнен",
            content = @Content
    )
    public ResponseEntity<Page<TicketResponse>> searchTickets(
            @Parameter(description = "Поисковый запрос", example = "crash", required = true)
            @RequestParam String q,
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ticketService.searchTickets(q, pageable));
    }


    @GetMapping("/customer/{customerId}")
    @Operation(
            summary = "Получить тикеты клиента",
            description = """
                    Возвращает все тикеты, созданные указанным клиентом.
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Тикеты клиента получены",
            content = @Content
    )
    public ResponseEntity<Page<TicketResponse>> getTicketsByCustomer(
            @Parameter(description = "ID клиента", example = "5", required = true)
            @PathVariable Integer customerId,
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ticketService.getTicketsByCustomer(customerId, pageable));
    }

    @GetMapping("/agent/{agentId}")
    @Operation(
            summary = "Получить тикеты агента",
            description = """
                    Возвращает все тикеты, назначенные на указанного агента.
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Тикеты агента получены",
            content = @Content
    )
    public ResponseEntity<Page<TicketResponse>> getTicketsByAgent(
            @Parameter(description = "ID агента", example = "10", required = true)
            @PathVariable Integer agentId,
            @ParameterObject
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ticketService.getTicketsByAgent(agentId, pageable));
    }

    @GetMapping("/unassigned")
    @Operation(
            summary = "Получить неназначенные тикеты",
            description = """
                    Возвращает тикеты, которые еще не назначены ни одному агенту.
                    Полезно для распределения нагрузки между агентами.
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Неназначенные тикеты получены",
            content = @Content
    )
    public ResponseEntity<Page<TicketResponse>> getUnassignedTickets(
            @ParameterObject
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ticketService.getUnassignedTickets(pageable));
    }

    @PostMapping("/{id}/assign-agent")
    @Operation(
            summary = "Назначить агента на тикет",
            description = """
                    Назначает агента на тикет. Автоматически создает запись в истории изменений.
                    
                    - Агент должен существовать и быть активным
                    - Тикет не должен быть закрыт
                    """,
            tags = {"Tickets"}
    )
    @ApiResponse(
            responseCode = "200",
            description = "Агент успешно назначен",
            content = @Content
    )
    @ApiResponse(
            responseCode = "400",
            description = "Неверные входные данные или тикет закрыт",
            content = @Content
    )
    @ApiResponse(
            responseCode = "404",
            description = "Тикет или агент не найден",
            content = @Content
    )
    public ResponseEntity<TicketResponse> assignAgent(
            @Parameter(description = "ID тикета", example = "1", required = true)
            @PathVariable Integer id,
            @RequestBody java.util.Map<String, Integer> request) {
        Integer agentId = request.get("agentId");
        return ResponseEntity.ok(ticketService.assignAgent(id, agentId));
    }
}

