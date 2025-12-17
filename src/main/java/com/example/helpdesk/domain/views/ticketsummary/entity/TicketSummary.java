package com.example.helpdesk.domain.views.ticketsummary.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;
import java.time.LocalDateTime;

@Entity
@Immutable
@Getter
@Table(name = "v_ticket_summary")
public class TicketSummary {

    @Id
    @Column(name = "ticket_id")
    private Long ticketId;

    @Column(name = "subject")
    private String subject;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    // Клиент
    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "customer_email")
    private String customerEmail;

    @Column(name = "customer_first_name")
    private String customerFirstName;

    @Column(name = "customer_last_name")
    private String customerLastName;

    @Column(name = "customer_full_name")
    private String customerFullName;

    // Агент
    @Column(name = "assigned_agent_id")
    private Long assignedAgentId;

    @Column(name = "agent_email")
    private String agentEmail;

    @Column(name = "agent_first_name")
    private String agentFirstName;

    @Column(name = "agent_last_name")
    private String agentLastName;

    @Column(name = "agent_full_name")
    private String agentFullName;

    // Статус, приоритет, категория
    @Column(name = "status_id")
    private Long statusId;

    @Column(name = "status_name")
    private String statusName;

    @Column(name = "priority_id")
    private Long priorityId;

    @Column(name = "priority_name")
    private String priorityName;

    @Column(name = "priority_level")
    private Integer priorityLevel;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name")
    private String categoryName;

    // Статистика
    @Column(name = "comment_count")
    private Long commentCount;

    @Column(name = "history_entry_count")
    private Long historyEntryCount;

    // Вычисляемые поля
    @Column(name = "is_closed")
    private Boolean isClosed;

    @Column(name = "resolution_time_hours")
    private Double resolutionTimeHours;

    @Column(name = "is_unassigned")
    private Boolean isUnassigned;
}
