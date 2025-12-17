package com.example.helpdesk.domain.tickethistory.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketHistoryResponse {
    private Integer historyId;
    private Integer ticketId;
    private String ticketSubject;
    private Integer changedByUserId;
    private String changedByUserFirstName;
    private String changedByUserLastName;
    private String changedByUserEmail;
    private Integer oldStatusId;
    private String oldStatusName;
    private Integer newStatusId;
    private String newStatusName;
    private Integer oldAgentId;
    private String oldAgentName;
    private Integer newAgentId;
    private String newAgentName;
    private LocalDateTime changedAt;
    private String comment;
}

