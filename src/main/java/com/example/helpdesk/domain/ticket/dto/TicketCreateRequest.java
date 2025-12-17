package com.example.helpdesk.domain.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketCreateRequest {

    @NotNull(message = "Customer email is required")
    @NotBlank(message = "Customer email cannot be blank")
    private String customerEmail;

    private String agentEmail;
    

    @NotNull(message = "Category name is required")
    @NotBlank(message = "Category name cannot be blank")
    private String categoryName;

    @NotNull(message = "Priority name is required")
    @NotBlank(message = "Priority name cannot be blank")
    private String priorityName;

    @NotNull(message = "Subject is required")
    @NotBlank(message = "Subject cannot be blank")
    private String subject;

    @NotNull(message = "Description is required")
    @NotBlank(message = "Description cannot be blank")
    private String description;
}

