package com.example.helpdesk.domain.ticket.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "ticket_statuses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TicketStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "status_id")
    private Integer statusId;

    @Column(name = "status_name", nullable = false, unique = true, length = 50)
    private String statusName;

    @Column(name = "status_order", nullable = false, unique = true)
    private Integer statusOrder;

    @OneToMany(mappedBy = "status", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Ticket> tickets;

    @OneToMany(mappedBy = "oldStatus", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TicketHistory> oldStatusHistories;

    @OneToMany(mappedBy = "newStatus", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TicketHistory> newStatusHistories;
}

