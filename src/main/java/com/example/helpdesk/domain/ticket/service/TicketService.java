package com.example.helpdesk.domain.ticket.service;

import com.example.helpdesk.domain.category.repository.CategoryRepository;
import com.example.helpdesk.domain.constants.RoleConstants;
import com.example.helpdesk.domain.constants.TicketStatusConstants;
import com.example.helpdesk.domain.ticket.dto.TicketCreateRequest;
import com.example.helpdesk.domain.ticket.dto.TicketStatusChangeRequest;
import com.example.helpdesk.domain.ticket.dto.TicketUpdateRequest;
import com.example.helpdesk.domain.ticket.dto.TicketResponse;
import com.example.helpdesk.domain.category.entity.Category;
import com.example.helpdesk.domain.ticket.entity.TicketPriority;
import com.example.helpdesk.domain.ticket.entity.TicketStatus;
import com.example.helpdesk.domain.ticket.entity.Ticket;
import com.example.helpdesk.domain.ticket.mapper.TicketMapper;
import com.example.helpdesk.domain.ticket.repository.TicketPriorityRepository;
import com.example.helpdesk.domain.ticket.repository.TicketRepository;
import com.example.helpdesk.domain.ticket.repository.TicketStatusRepository;
import com.example.helpdesk.domain.user.entity.User;
import com.example.helpdesk.exception.customexceptions.BusinessLogicException;
import com.example.helpdesk.exception.customexceptions.EntityNotFoundException;
import com.example.helpdesk.exception.ErrorCode;
import com.example.helpdesk.domain.user.repository.UserRepository;
import com.example.helpdesk.exception.util.EntityNotFoundExceptionHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TicketStatusRepository ticketStatusRepository;
    private final TicketPriorityRepository ticketPriorityRepository;
    private final TicketMapper ticketMapper;

    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable)
                .map(ticketMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Integer id) {
        Ticket ticket = EntityNotFoundExceptionHelper.findByIdOrThrow(
                ticketRepository, id, "Ticket");
        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse createTicket(TicketCreateRequest request) {
        User customer = userRepository.findByEmail(request.getCustomerEmail().trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Customer with email " + request.getCustomerEmail() + " not found"));

        // если агент указан, находим его (валидация роли выполняется триггером trg_check_ticket_roles)
        User agent = null;
        if (request.getAgentEmail() != null && !request.getAgentEmail().trim().isEmpty()) {
            agent = userRepository.findByEmail(request.getAgentEmail().trim().toLowerCase())
                    .orElseThrow(() -> new EntityNotFoundException("Agent with email " + request.getAgentEmail() + " not found"));
        }

        Category category = categoryRepository.findByCategoryName(request.getCategoryName())
                .orElseThrow(() -> new EntityNotFoundException("Category " + request.getCategoryName() + " not found"));

        TicketPriority priority = ticketPriorityRepository.findByPriorityName(request.getPriorityName().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Priority " + request.getPriorityName() + " not found"));

        TicketStatus status = ticketStatusRepository.findByStatusName(TicketStatusConstants.OPEN)
                .orElseThrow(() -> new BusinessLogicException(ErrorCode.BUSINESS_LOGIC_ERROR,
                        "Status 'open' not found in TicketStatuses"));


        Ticket ticket = new Ticket();
        ticket.setCustomer(customer);
        ticket.setAssignedAgent(agent);
        ticket.setCategory(category);
        ticket.setStatus(status);
        ticket.setPriority(priority);
        ticket.setSubject(request.getSubject().trim());
        ticket.setDescription(request.getDescription().trim());

        ticket = ticketRepository.save(ticket);
        // запись в историю создается триггером trg_log_ticket_creation

        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse updateTicket(Integer id, TicketUpdateRequest request) {
        Ticket ticket = EntityNotFoundExceptionHelper.findByIdOrThrow(
                ticketRepository, id, "Ticket");

        if (request.getAssignedAgentId() != null) {
            User agent = EntityNotFoundExceptionHelper.findByIdOrThrow(
                    userRepository, request.getAssignedAgentId(), "User");
            ticket.setAssignedAgent(agent);
        }

        if (request.getCategoryId() != null) {
            Category category = EntityNotFoundExceptionHelper.findByIdOrThrow(
                    categoryRepository, request.getCategoryId(), "Category");
            ticket.setCategory(category);
        }

        if (request.getStatusId() != null) {
            TicketStatus status = EntityNotFoundExceptionHelper.findByIdOrThrow(
                    ticketStatusRepository, request.getStatusId(), "TicketStatus");
            ticket.setStatus(status);
        }

        if (request.getPriorityId() != null) {
            TicketPriority priority = EntityNotFoundExceptionHelper.findByIdOrThrow(
                    ticketPriorityRepository, request.getPriorityId(), "TicketPriority");
            ticket.setPriority(priority);
        }

        if (request.getSubject() != null && !request.getSubject().isBlank()) {
            ticket.setSubject(request.getSubject());
        }

        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            ticket.setDescription(request.getDescription());
        }

        ticket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public void deleteTicket(Integer id) {
        EntityNotFoundExceptionHelper.existsOrThrow(ticketRepository, id, "Ticket");
        ticketRepository.deleteById(id);
    }

    @Transactional
    public TicketResponse changeTicketStatus(Integer ticketId, TicketStatusChangeRequest request) {
        User changedByUser = userRepository.findByEmail(request.getChangedByEmail().trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Active user with email " + request.getChangedByEmail() + " not found"));

        if (!changedByUser.getIsActive()) {
            throw new BusinessLogicException(ErrorCode.BUSINESS_LOGIC_ERROR,
                    "User with email " + request.getChangedByEmail() + " is not active");
        }

        // только агенты и админы могут менять статусы
        String userRole = changedByUser.getRole().getRoleName();
        if (!RoleConstants.isAdministrativeRole(userRole)) {
            throw new BusinessLogicException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "User with role " + userRole + " cannot change ticket statuses");
        }

        Ticket ticket = EntityNotFoundExceptionHelper.findByIdOrThrow(
                ticketRepository, ticketId, "Ticket");

        TicketStatus oldStatus = ticket.getStatus();
        String oldStatusName = oldStatus.getStatusName();
        User oldAgent = ticket.getAssignedAgent();

        // агент может менять статус только своих тикетов
        if (RoleConstants.AGENT.equals(userRole) && oldAgent != null && !oldAgent.getUserId().equals(changedByUser.getUserId())) {
            throw new BusinessLogicException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Agent can only change status of their own tickets");
        }

        TicketStatus newStatus = ticketStatusRepository.findByStatusName(request.getNewStatusName().trim().toLowerCase())
                .orElseThrow(() -> new EntityNotFoundException("Status " + request.getNewStatusName() + " not found"));

        String newStatusName = newStatus.getStatusName();

        // нельзя менять статус на тот же самый
        if (oldStatus.getStatusId().equals(newStatus.getStatusId())) {
            throw new BusinessLogicException(ErrorCode.BUSINESS_LOGIC_ERROR,
                    "Ticket is already in status " + request.getNewStatusName());
        }

        // из closed в open/in_progress/on_hold нельзя
        if (TicketStatusConstants.CLOSED.equals(oldStatusName) && !TicketStatusConstants.CLOSED.equals(newStatusName)) {
            throw new BusinessLogicException(ErrorCode.BUSINESS_LOGIC_ERROR,
                    "Cannot change closed ticket (id=" + ticketId + ") to status " + newStatusName);
        }

        // нельзя перевести resolved обратно в открытые статусы (только в closed)
        if (TicketStatusConstants.RESOLVED.equals(oldStatusName) 
                && !TicketStatusConstants.CLOSED.equals(newStatusName) 
                && !TicketStatusConstants.RESOLVED.equals(newStatusName)) {
            throw new BusinessLogicException(ErrorCode.BUSINESS_LOGIC_ERROR,
                    "Ticket in status 'resolved' can only be changed to 'closed'");
        }

        // Обновление статуса тикета
        ticket.setStatus(newStatus);
        ticket = ticketRepository.save(ticket);
        // Запись в историю создается автоматически триггером trg_log_status_change

        return ticketMapper.toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> searchTickets(String searchTerm, Pageable pageable) {
        return ticketRepository.searchBySubjectOrDescription(searchTerm, pageable)
                .map(ticketMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getTicketsByCustomer(Integer customerId, Pageable pageable) {
        return ticketRepository.findByCustomerUserId(customerId, pageable)
                .map(ticketMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getTicketsByAgent(Integer agentId, Pageable pageable) {
        return ticketRepository.findByAssignedAgentUserId(agentId, pageable)
                .map(ticketMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getUnassignedTickets(Pageable pageable) {
        return ticketRepository.findUnassignedTickets(pageable)
                .map(ticketMapper::toResponse);
    }

    @Transactional
    public TicketResponse assignAgent(Integer ticketId, Integer agentId) {
        Ticket ticket = EntityNotFoundExceptionHelper.findByIdOrThrow(
                ticketRepository, ticketId, "Ticket");

        if (TicketStatusConstants.CLOSED.equals(ticket.getStatus().getStatusName())) {
            throw new BusinessLogicException(ErrorCode.INVALID_OPERATION, 
                    "Cannot assign agent to closed ticket");
        }

        if (agentId == null) {
            ticket.setAssignedAgent(null);
        } else {
            User agent = EntityNotFoundExceptionHelper.findByIdOrThrow(
                    userRepository, agentId, "User");
            ticket.setAssignedAgent(agent);
        }

        ticket = ticketRepository.save(ticket);
        return ticketMapper.toResponse(ticket);
    }
}

