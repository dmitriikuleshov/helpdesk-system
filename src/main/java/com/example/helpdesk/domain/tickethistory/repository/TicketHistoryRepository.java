package com.example.helpdesk.domain.tickethistory.repository;

import com.example.helpdesk.domain.ticket.entity.TicketHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Integer> {

    List<TicketHistory> findByTicketTicketIdOrderByChangedAtDesc(Integer ticketId);

    @Query("""
            SELECT th FROM TicketHistory th
            WHERE th.changedByUser.userId = :userId
            ORDER BY th.changedAt DESC
           """)
    List<TicketHistory> findByChangedByUserUserIdOrderByChangedAtDesc(Integer userId);
}
