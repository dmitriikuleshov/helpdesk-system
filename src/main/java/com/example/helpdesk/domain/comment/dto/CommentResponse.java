package com.example.helpdesk.domain.comment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {
    
    private Integer commentId;
    private Integer ticketId;
    private Integer userId;
    private String userEmail;
    private String userName;
    private String commentText;
    private Boolean isInternal;
    private LocalDateTime createdAt;
}

