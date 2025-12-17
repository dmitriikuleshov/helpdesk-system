package com.example.helpdesk.domain.views.categoryticketstats.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;
import java.math.BigDecimal;

@Entity
@Immutable
@Getter
@Table(name = "v_category_ticket_stats")
public class CategoryTicketStats {

    @Id
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name")
    private String categoryName;

    // Общая статистика
    @Column(name = "ticket_count")
    private Long ticketCount;

    @Column(name = "completed_tickets")
    private Long completedTickets;

    @Column(name = "open_tickets")
    private Long openTickets;

    // Статистика по статусам
    @Column(name = "open_status_count")
    private Long openStatusCount;

    @Column(name = "in_progress_status_count")
    private Long inProgressStatusCount;

    @Column(name = "on_hold_status_count")
    private Long onHoldStatusCount;

    @Column(name = "resolved_status_count")
    private Long resolvedStatusCount;

    @Column(name = "closed_status_count")
    private Long closedStatusCount;

    // Статистика по приоритетам
    @Column(name = "critical_count")
    private Long criticalCount;

    @Column(name = "high_count")
    private Long highCount;

    @Column(name = "medium_count")
    private Long mediumCount;

    @Column(name = "low_count")
    private Long lowCount;

    // Средние значения
    @Column(name = "avg_priority_level")
    private BigDecimal avgPriorityLevel;

    @Column(name = "avg_resolution_time_hours")
    private Double avgResolutionTimeHours;

    // Процент завершения
    @Column(name = "completion_percentage")
    private BigDecimal completionPercentage;
}
