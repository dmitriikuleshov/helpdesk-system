package com.example.helpdesk.domain.article.repository;

import com.example.helpdesk.domain.article.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Integer> {
    
    Page<Article> findByIsPublishedTrue(Pageable pageable);

    @Query("""
            SELECT a FROM Article a
            WHERE a.isPublished = true
            AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(a.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
           """)
    Page<Article> searchByTitleOrContent(@Param("searchTerm") String searchTerm, Pageable pageable);
}

