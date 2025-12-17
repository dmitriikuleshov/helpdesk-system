package com.example.helpdesk.domain.views.ticketsummary.service;


import com.example.helpdesk.domain.views.ticketsummary.entity.TicketSummary;
import com.example.helpdesk.domain.views.ticketsummary.repository.TicketSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketSummaryService {

    private final TicketSummaryRepository repository;

    public Optional<TicketSummary> getTicketById(Long id) {
        return repository.findById(id);
    }

    public List<TicketSummary> searchByCustomerEmail(String email) {
        return repository.findByCustomerEmail(email);
    }

}
