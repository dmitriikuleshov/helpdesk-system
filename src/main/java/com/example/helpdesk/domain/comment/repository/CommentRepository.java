package com.example.helpdesk.domain.comment.repository;

import com.example.helpdesk.domain.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CommentRepository extends JpaRepository<Comment, Integer> {

    List<Comment> findByTicketTicketIdOrderByCreatedAtDesc(Integer ticketId);

    Page<Comment> findByTicketTicketId(Integer ticketId, Pageable pageable);
}
