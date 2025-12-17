package com.example.helpdesk.domain.comment.mapper;

import com.example.helpdesk.domain.comment.dto.CommentResponse;
import com.example.helpdesk.domain.comment.entity.Comment;
import org.springframework.stereotype.Component;


@Component
public class CommentMapper {
    
    public CommentResponse toResponse(Comment comment) {
        if (comment == null) {
            return null;
        }
        
        CommentResponse response = new CommentResponse();
        response.setCommentId(comment.getCommentId());
        response.setCommentText(comment.getCommentText());
        response.setIsInternal(comment.getIsInternal());
        response.setCreatedAt(comment.getCreatedAt());
        
        if (comment.getTicket() != null) {
            response.setTicketId(comment.getTicket().getTicketId());
        }
        
        if (comment.getUser() != null) {
            response.setUserId(comment.getUser().getUserId());
            response.setUserEmail(comment.getUser().getEmail());
            response.setUserName(
                    comment.getUser().getFirstName() + " " + comment.getUser().getLastName()
            );
        }
        
        return response;
    }
}

