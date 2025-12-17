package com.example.helpdesk.domain.views.agentstats.controller;

import com.example.helpdesk.domain.views.agentstats.entity.AgentStats;
import com.example.helpdesk.domain.views.agentstats.service.AgentStatsService;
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
@RequestMapping("/api/agent-stats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Agent Statistics", description = "API for viewing agent statistics and workload")
public class AgentStatsController {

    private final AgentStatsService service;

    @GetMapping("/{agentId}")
    @Operation(
            summary = "Получить статистику агента по ID",
            description = """
                    Возвращает детальную статистику работы агента, включая количество открытых,
                    решенных и закрытых тикетов, а также общую нагрузку.
                    Данные агрегируются из представления базы данных.
                    """,
            tags = {"Agent Statistics"}
    )
    @ApiResponse(responseCode = "200", description = "Статистика агента успешно получена", content = @Content)
    @ApiResponse(responseCode = "404", description = "Агент не найден", content = @Content)
    public ResponseEntity<AgentStats> getAgentStatsById(
            @Parameter(description = "ID агента", example = "1", required = true)
            @PathVariable Long agentId) {
        return service.getAgentStatsById(agentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    @Operation(
            summary = "Получить список активных агентов",
            description = """
                    Возвращает статистику всех активных агентов в системе.
                    Активные агенты — это пользователи с ролью AGENT или ADMIN,
                    у которых флаг активности установлен в true.
                    """,
            tags = {"Agent Statistics"}
    )
    @ApiResponse(responseCode = "200", description = "Список активных агентов успешно получен", content = @Content)
    public ResponseEntity<List<AgentStats>> getActiveAgents() {
        return ResponseEntity.ok(service.getActiveAgents());
    }

    @GetMapping("/inactive")
    @Operation(
            summary = "Получить список неактивных агентов",
            description = """
                    Возвращает статистику неактивных агентов.
                    Неактивные агенты — это пользователи, у которых флаг активности
                    установлен в false. Полезно для анализа истории работы.
                    """,
            tags = {"Agent Statistics"}
    )
    @ApiResponse(responseCode = "200", description = "Список неактивных агентов успешно получен", content = @Content)
    public ResponseEntity<List<AgentStats>> getInactiveAgents() {
        return ResponseEntity.ok(service.getInactiveAgents());
    }

    @GetMapping("/search/email")
    @Operation(
            summary = "Найти статистику агента по email",
            description = """
                    Возвращает статистику агента по его email адресу.
                    Удобно для быстрого поиска информации о нагрузке конкретного сотрудника.
                    
                    - Email должен точно совпадать (регистр не учитывается)
                    - Возвращается информация только для агентов и администраторов
                    """,
            tags = {"Agent Statistics"}
    )
    @ApiResponse(responseCode = "200", description = "Статистика агента успешно получена", content = @Content)
    @ApiResponse(responseCode = "404", description = "Агент с указанным email не найден", content = @Content)
    public ResponseEntity<AgentStats> getAgentStatsByEmail(
            @Parameter(description = "Email агента", example = "agent@example.com", required = true)
            @RequestParam String email) {
        return service.getAgentStatsByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/overloaded")
    @Operation(
            summary = "Получить список перегруженных агентов",
            description = """
                    Возвращает список агентов, у которых количество открытых тикетов
                    превышает указанный порог.
                    
                    - По умолчанию порог равен 10 тикетам
                    - Учитываются только открытые тикеты (статус NEW или IN_PROGRESS)
                    """,
            tags = {"Agent Statistics"}
    )
    @ApiResponse(responseCode = "200", description = "Список перегруженных агентов успешно получен", content = @Content)
    public ResponseEntity<List<AgentStats>> getOverloadedAgents(
            @Parameter(description = "Пороговое значение открытых тикетов", example = "10")
            @RequestParam(defaultValue = "10") Long threshold) {
        return ResponseEntity.ok(service.getOverloadedAgents(threshold));
    }

}
