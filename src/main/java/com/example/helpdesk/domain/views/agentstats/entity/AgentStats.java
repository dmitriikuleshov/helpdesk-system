package com.example.helpdesk.domain.views.agentstats.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;
import java.math.BigDecimal;

@Entity
@Immutable
@Getter
@Table(name = "v_agent_stats")
public class AgentStats {

    @Id
    @Column(name = "agent_id")
    private Long agentId;

    @Column(name = "agent_email")
    private String agentEmail;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "agent_full_name")
    private String agentFullName;

    @Column(name = "agent_is_active")
    private Boolean agentIsActive;

    // Общая статистика
    @Column(name = "total_assigned_tickets")
    private Long totalAssignedTickets;

    @Column(name = "completed_tickets")
    private Long completedTickets;

    @Column(name = "open_tickets")
    private Long openTickets;

    @Column(name = "new_tickets")
    private Long newTickets;

    @Column(name = "in_progress_tickets")
    private Long inProgressTickets;

    @Column(name = "on_hold_tickets")
    private Long onHoldTickets;

    @Column(name = "resolved_tickets")
    private Long resolvedTickets;

    @Column(name = "closed_tickets")
    private Long closedTickets;

    // Статистика по приоритетам
    @Column(name = "critical_tickets")
    private Long criticalTickets;

    @Column(name = "high_tickets")
    private Long highTickets;

    @Column(name = "medium_tickets")
    private Long mediumTickets;

    @Column(name = "low_tickets")
    private Long lowTickets;

    // Временные метрики
    @Column(name = "avg_resolution_time_hours")
    private Double avgResolutionTimeHours;

    @Column(name = "min_resolution_time_hours")
    private Double minResolutionTimeHours;

    @Column(name = "max_resolution_time_hours")
    private Double maxResolutionTimeHours;

    // Процент завершения
    @Column(name = "completion_percentage")
    private BigDecimal completionPercentage;

}
