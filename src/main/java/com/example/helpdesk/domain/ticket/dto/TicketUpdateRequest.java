package com.example.helpdesk.domain.ticket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketUpdateRequest {
    private Integer assignedAgentId;
    private Integer categoryId;
    private Integer statusId;
    private Integer priorityId;
    private String subject;
    private String description;
}

