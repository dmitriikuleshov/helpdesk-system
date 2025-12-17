package com.example.helpdesk.domain.tickethistory.mapper;

import com.example.helpdesk.domain.ticket.entity.TicketHistory;
import com.example.helpdesk.domain.tickethistory.dto.TicketHistoryResponse;
import org.springframework.stereotype.Component;


@Component
public class TicketHistoryMapper {
    
    public TicketHistoryResponse toResponse(TicketHistory history) {
        if (history == null) {
            return null;
        }
        
        TicketHistoryResponse response = new TicketHistoryResponse();
        response.setHistoryId(history.getHistoryId());
        response.setChangedAt(history.getChangedAt());
        response.setComment(history.getComment());
        
        if (history.getTicket() != null) {
            response.setTicketId(history.getTicket().getTicketId());
            response.setTicketSubject(history.getTicket().getSubject());
        }
        
        if (history.getChangedByUser() != null) {
            response.setChangedByUserId(history.getChangedByUser().getUserId());
            response.setChangedByUserFirstName(history.getChangedByUser().getFirstName());
            response.setChangedByUserLastName(history.getChangedByUser().getLastName());
            response.setChangedByUserEmail(history.getChangedByUser().getEmail());
        }
        
        if (history.getOldStatus() != null) {
            response.setOldStatusId(history.getOldStatus().getStatusId());
            response.setOldStatusName(history.getOldStatus().getStatusName());
        }
        
        if (history.getNewStatus() != null) {
            response.setNewStatusId(history.getNewStatus().getStatusId());
            response.setNewStatusName(history.getNewStatus().getStatusName());
        }
        
        if (history.getOldAgent() != null) {
            response.setOldAgentId(history.getOldAgent().getUserId());
            response.setOldAgentName(
                    history.getOldAgent().getFirstName() + " " + history.getOldAgent().getLastName()
            );
        }
        
        if (history.getNewAgent() != null) {
            response.setNewAgentId(history.getNewAgent().getUserId());
            response.setNewAgentName(
                    history.getNewAgent().getFirstName() + " " + history.getNewAgent().getLastName()
            );
        }
        
        return response;
    }
}

