package com.example.helpdesk.domain.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketStatusChangeRequest {

    @NotNull(message = "New status name is required")
    @NotBlank(message = "New status name cannot be blank")
    private String newStatusName;

    @NotNull(message = "Changed by email is required")
    @NotBlank(message = "Changed by email cannot be blank")
    private String changedByEmail;

    private String comment;
}

