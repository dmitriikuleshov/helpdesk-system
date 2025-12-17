package com.example.helpdesk.domain.article.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "article_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@IdClass(ArticleCategory.ArticleCategoryId.class)
public class ArticleCategory implements Serializable {

    @Id
    @Column(name = "article_id")
    private Integer articleId;

    @Id
    @Column(name = "category_id")
    private Integer categoryId;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleCategoryId implements Serializable {
        private Integer articleId;
        private Integer categoryId;
    }
}

