package com.example.helpdesk.domain.ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {
    private Integer ticketId;
    private Integer customerId;
    private String customerEmail;
    private String customerFirstName;
    private String customerLastName;
    private Integer assignedAgentId;
    private String assignedAgentEmail;
    private String assignedAgentFirstName;
    private String assignedAgentLastName;
    private Integer categoryId;
    private String categoryName;
    private Integer statusId;
    private String statusName;
    private Integer priorityId;
    private String priorityName;
    private String subject;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;
}

