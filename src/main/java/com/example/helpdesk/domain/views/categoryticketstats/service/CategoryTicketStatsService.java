package com.example.helpdesk.domain.views.categoryticketstats.service;


import com.example.helpdesk.domain.views.categoryticketstats.entity.CategoryTicketStats;
import com.example.helpdesk.domain.views.categoryticketstats.repository.CategoryTicketStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryTicketStatsService {

    private final CategoryTicketStatsRepository repository;

    public List<CategoryTicketStats> getAllCategoryStats() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "ticketCount"));
    }

    public Optional<CategoryTicketStats> getCategoryStatsById(Long categoryId) {
        return repository.findById(categoryId);
    }

    public List<CategoryTicketStats> getCategoriesWithHighOpenTickets(Long threshold) {
        return repository.findCategoriesWithHighOpenTickets(threshold);
    }

    public List<CategoryTicketStats> searchByCategoryName(String categoryName) {
        return repository.findByCategoryNameContainingIgnoreCase(categoryName);
    }


    public List<CategoryTicketStats> getTopBusyCategories(int limit) {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "ticketCount"))
                .stream()
                .limit(limit)
                .toList();
    }

    public long getTotalCategoriesCount() {
        return repository.count();
    }
}
