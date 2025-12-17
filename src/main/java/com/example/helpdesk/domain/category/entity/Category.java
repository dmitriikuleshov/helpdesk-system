package com.example.helpdesk.domain.category.entity;

import com.example.helpdesk.domain.article.entity.Article;
import com.example.helpdesk.domain.ticket.entity.Ticket;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "category_name", nullable = false, length = 100)
    private String categoryName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    @JsonIgnoreProperties(value = {"subCategories", "tickets", "articles", "hibernateLazyInitializer", "handler"}, allowSetters = true)
    private Category parentCategory;

    @OneToMany(mappedBy = "parentCategory", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = {"parentCategory", "tickets", "articles", "hibernateLazyInitializer", "handler"}, allowSetters = true)
    private List<Category> subCategories = new ArrayList<>();

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"category", "customer", "assignedAgent", "status", "priority", "history", "comments"})
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<Ticket> tickets = new ArrayList<>();

    @ManyToMany(mappedBy = "categories", fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"categories", "author"})
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<Article> articles = new ArrayList<>();
}
