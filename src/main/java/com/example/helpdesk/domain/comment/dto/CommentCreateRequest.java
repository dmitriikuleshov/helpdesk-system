package com.example.helpdesk.domain.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentCreateRequest {

    @NotNull(message = "Ticket ID is required")
    private Integer ticketId;

    @NotNull(message = "User ID is required")
    private Integer userId;

    @NotNull(message = "Comment text is required")
    @NotBlank(message = "Comment text cannot be blank")
    private String commentText;

    private Boolean isInternal = false;
}

