package com.example.helpdesk.domain.user.entity;

import com.example.helpdesk.domain.article.entity.Article;
import com.example.helpdesk.domain.comment.entity.Comment;
import com.example.helpdesk.domain.ticket.entity.Ticket;
import com.example.helpdesk.domain.ticket.entity.TicketHistory;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    @NotNull
    @JsonIgnoreProperties(value = {"users", "hibernateLazyInitializer", "handler"}, allowSetters = true)
    private Role role;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    @NotBlank
    @Email
    private String email;

    @Column(name = "first_name", nullable = false, length = 255)
    @NotBlank
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 255)
    @NotBlank
    private String lastName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "is_active", nullable = false)
    @NotNull
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @NotNull
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Ticket> customerTickets;

    @OneToMany(mappedBy = "assignedAgent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Ticket> assignedTickets;

    @OneToMany(mappedBy = "changedByUser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TicketHistory> ticketHistories;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Article> articles;
}

