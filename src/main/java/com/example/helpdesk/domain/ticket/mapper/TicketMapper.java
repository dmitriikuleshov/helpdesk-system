package com.example.helpdesk.domain.ticket.mapper;

import com.example.helpdesk.domain.ticket.dto.TicketResponse;
import com.example.helpdesk.domain.ticket.entity.Ticket;
import org.springframework.stereotype.Component;


@Component
public class TicketMapper {
    
    public TicketResponse toResponse(Ticket ticket) {
        if (ticket == null) {
            return null;
        }
        
        TicketResponse response = new TicketResponse();
        response.setTicketId(ticket.getTicketId());

        if (ticket.getCustomer() != null) {
            response.setCustomerId(ticket.getCustomer().getUserId());
            response.setCustomerEmail(ticket.getCustomer().getEmail());
            response.setCustomerFirstName(ticket.getCustomer().getFirstName());
            response.setCustomerLastName(ticket.getCustomer().getLastName());
        }

        if (ticket.getAssignedAgent() != null) {
            response.setAssignedAgentId(ticket.getAssignedAgent().getUserId());
            response.setAssignedAgentEmail(ticket.getAssignedAgent().getEmail());
            response.setAssignedAgentFirstName(ticket.getAssignedAgent().getFirstName());
            response.setAssignedAgentLastName(ticket.getAssignedAgent().getLastName());
        }

        if (ticket.getCategory() != null) {
            response.setCategoryId(ticket.getCategory().getCategoryId());
            response.setCategoryName(ticket.getCategory().getCategoryName());
        }

        if (ticket.getStatus() != null) {
            response.setStatusId(ticket.getStatus().getStatusId());
            response.setStatusName(ticket.getStatus().getStatusName());
        }

        if (ticket.getPriority() != null) {
            response.setPriorityId(ticket.getPriority().getPriorityId());
            response.setPriorityName(ticket.getPriority().getPriorityName());
        }

        response.setSubject(ticket.getSubject());
        response.setDescription(ticket.getDescription());
        response.setCreatedAt(ticket.getCreatedAt());
        response.setUpdatedAt(ticket.getUpdatedAt());
        response.setClosedAt(ticket.getClosedAt());
        
        return response;
    }
}

