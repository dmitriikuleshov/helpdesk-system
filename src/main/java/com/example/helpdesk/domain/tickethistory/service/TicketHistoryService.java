package com.example.helpdesk.domain.tickethistory.service;

import com.example.helpdesk.domain.ticket.repository.TicketRepository;
import com.example.helpdesk.domain.tickethistory.dto.TicketHistoryResponse;
import com.example.helpdesk.domain.tickethistory.mapper.TicketHistoryMapper;
import com.example.helpdesk.domain.tickethistory.repository.TicketHistoryRepository;
import com.example.helpdesk.domain.user.repository.UserRepository;
import com.example.helpdesk.exception.util.EntityNotFoundExceptionHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {

    private final TicketHistoryRepository ticketHistoryRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketHistoryMapper ticketHistoryMapper;


    @Transactional(readOnly = true)
    public List<TicketHistoryResponse> getTicketHistory(Integer ticketId) {
        EntityNotFoundExceptionHelper.existsOrThrow(ticketRepository, ticketId, "Ticket");
        return ticketHistoryRepository.findByTicketTicketIdOrderByChangedAtDesc(ticketId)
                .stream()
                .map(ticketHistoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketHistoryResponse> getHistoryByUser(Integer userId) {
        EntityNotFoundExceptionHelper.existsOrThrow(userRepository, userId, "User");
        return ticketHistoryRepository.findByChangedByUserUserIdOrderByChangedAtDesc(userId)
                .stream()
                .map(ticketHistoryMapper::toResponse)
                .collect(Collectors.toList());
    }
}

