package com.example.helpdesk.domain.ticket.repository;

import com.example.helpdesk.domain.ticket.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    Page<Ticket> findByCustomerUserId(Integer customerId, Pageable pageable);

    Page<Ticket> findByAssignedAgentUserId(Integer agentId, Pageable pageable);

    @Query("""
            SELECT t FROM Ticket t
            WHERE LOWER(t.subject) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
               OR LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
           """)
    Page<Ticket> searchBySubjectOrDescription(@Param("searchTerm") String searchTerm, Pageable pageable);


    @Query("""
            SELECT t FROM Ticket t
            WHERE t.assignedAgent IS NULL
           """)
    Page<Ticket> findUnassignedTickets(Pageable pageable);
}
