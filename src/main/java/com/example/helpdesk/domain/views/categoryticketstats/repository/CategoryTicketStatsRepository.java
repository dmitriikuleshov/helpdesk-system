package com.example.helpdesk.domain.views.categoryticketstats.repository;

import com.example.helpdesk.domain.views.categoryticketstats.entity.CategoryTicketStats;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryTicketStatsRepository extends ReadOnlyRepository<CategoryTicketStats, Long> {

    @Query("""
            SELECT c FROM CategoryTicketStats c
            WHERE c.openTickets > :threshold
            ORDER BY c.openTickets DESC
           """)
    List<CategoryTicketStats> findCategoriesWithHighOpenTickets(@Param("threshold") Long threshold);

    List<CategoryTicketStats> findByCategoryNameContainingIgnoreCase(String categoryName);
}
