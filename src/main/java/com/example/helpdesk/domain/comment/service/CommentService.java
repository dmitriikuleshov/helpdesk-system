package com.example.helpdesk.domain.comment.service;

import com.example.helpdesk.domain.comment.mapper.CommentMapper;
import com.example.helpdesk.domain.comment.repository.CommentRepository;
import com.example.helpdesk.domain.comment.dto.CommentCreateRequest;
import com.example.helpdesk.domain.comment.dto.CommentResponse;
import com.example.helpdesk.domain.comment.entity.Comment;
import com.example.helpdesk.domain.ticket.entity.Ticket;
import com.example.helpdesk.domain.user.entity.User;
import com.example.helpdesk.domain.ticket.repository.TicketRepository;
import com.example.helpdesk.domain.user.repository.UserRepository;
import com.example.helpdesk.exception.util.EntityNotFoundExceptionHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;


    @Transactional(readOnly = true)
    public CommentResponse getCommentById(Integer id) {
        Comment comment = EntityNotFoundExceptionHelper.findByIdOrThrow(
                commentRepository, id, "Comment");
        return commentMapper.toResponse(comment);
    }

    @Transactional
    public CommentResponse createComment(CommentCreateRequest request) {
        Ticket ticket = EntityNotFoundExceptionHelper.findByIdOrThrow(
                ticketRepository, request.getTicketId(), "Ticket");
        
        User user = EntityNotFoundExceptionHelper.findByIdOrThrow(
                userRepository, request.getUserId(), "User");

        // валидация прав на внутренние комментарии триггером trg_check_internal_comment_role
        boolean isInternal = request.getIsInternal() != null ? request.getIsInternal() : false;

        Comment comment = new Comment();
        comment.setTicket(ticket);
        comment.setUser(user);
        comment.setCommentText(request.getCommentText());
        comment.setIsInternal(isInternal);

        comment = commentRepository.save(comment);
        return commentMapper.toResponse(comment);
    }

    @Transactional
    public CommentResponse updateComment(Integer id, CommentCreateRequest request) {
        Comment comment = EntityNotFoundExceptionHelper.findByIdOrThrow(
                commentRepository, id, "Comment");

        if (request.getCommentText() != null && !request.getCommentText().isBlank()) {
            comment.setCommentText(request.getCommentText());
        }

        if (request.getIsInternal() != null) {
            comment.setIsInternal(request.getIsInternal());
        }

        comment = commentRepository.save(comment);
        return commentMapper.toResponse(comment);
    }

    @Transactional
    public void deleteComment(Integer id) {
        EntityNotFoundExceptionHelper.existsOrThrow(commentRepository, id, "Comment");
        commentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByTicket(Integer ticketId) {
        return commentRepository.findByTicketTicketIdOrderByCreatedAtDesc(ticketId).stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<CommentResponse> getCommentsByTicket(Integer ticketId, Pageable pageable) {
        return commentRepository.findByTicketTicketId(ticketId, pageable)
                .map(commentMapper::toResponse);
    }
}

