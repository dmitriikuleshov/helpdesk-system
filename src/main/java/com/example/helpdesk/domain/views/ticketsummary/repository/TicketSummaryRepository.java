package com.example.helpdesk.domain.views.ticketsummary.repository;

import com.example.helpdesk.domain.views.ticketsummary.entity.TicketSummary;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketSummaryRepository extends ReadOnlyRepository<TicketSummary, Long> {
    List<TicketSummary> findByCustomerEmail(String email);
}
