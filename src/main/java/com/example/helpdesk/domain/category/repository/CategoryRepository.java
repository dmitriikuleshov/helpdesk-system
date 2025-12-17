package com.example.helpdesk.domain.category.repository;

import com.example.helpdesk.domain.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {

    Optional<Category> findByCategoryName(String categoryName);

    @Query("""
            SELECT c FROM Category c
            WHERE c.parentCategory.categoryId = :parentId
           """)
    List<Category> findByParentCategoryId(@Param("parentId") Integer parentId);

    @Query("""
            SELECT COUNT(t) FROM Ticket t
            WHERE t.category.categoryId = :categoryId
           """)
    long countTicketsByCategoryId(@Param("categoryId") Integer categoryId);

    @Query(value = """
            SELECT COUNT(*) FROM article_categories
            WHERE category_id = :categoryId
           """, nativeQuery = true)
    long countArticlesByCategoryId(@Param("categoryId") Integer categoryId);

    @Query("""
            SELECT c FROM Category c
            LEFT JOIN FETCH c.parentCategory
            LEFT JOIN FETCH c.subCategories
            WHERE c.categoryId = :id
           """)
    Optional<Category> findByIdWithRelations(@Param("id") Integer id);

    @Query("""
            SELECT DISTINCT c FROM Category c
            LEFT JOIN FETCH c.parentCategory
            LEFT JOIN FETCH c.subCategories
           """)
    List<Category> findAllWithRelations();
}
