package com.example.helpdesk.domain.ticket.repository;

import com.example.helpdesk.domain.ticket.entity.TicketPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketPriorityRepository extends JpaRepository<TicketPriority, Integer> {
    Optional<TicketPriority> findByPriorityName(String priorityName);
}

