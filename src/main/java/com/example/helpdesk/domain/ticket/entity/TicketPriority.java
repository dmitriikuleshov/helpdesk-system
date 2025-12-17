package com.example.helpdesk.domain.ticket.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "ticket_priorities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TicketPriority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "priority_id")
    private Integer priorityId;

    @Column(name = "priority_name", nullable = false, unique = true, length = 50)
    private String priorityName;

    @Column(name = "priority_level", nullable = false, unique = true)
    private Integer priorityLevel;

    @OneToMany(mappedBy = "priority", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Ticket> tickets;
}

