package com.example.helpdesk.domain.category.service;

import com.example.helpdesk.domain.category.repository.CategoryRepository;
import com.example.helpdesk.domain.category.entity.Category;
import com.example.helpdesk.exception.customexceptions.ConflictException;
import com.example.helpdesk.exception.customexceptions.EntityNotFoundException;
import com.example.helpdesk.exception.ErrorCode;
import com.example.helpdesk.exception.customexceptions.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public Category getCategoryById(Integer id) {
        return categoryRepository.findByIdWithRelations(id)
                .orElseThrow(() -> new EntityNotFoundException("Category wit id " + id + " not found"));
    }

    @Transactional
    public Category createCategory(String categoryName, String description, Integer parentCategoryId) {
        validateCategoryNameUnique(categoryName);

        Category category = new Category();
        category.setCategoryName(categoryName);
        category.setDescription(description);

        if (parentCategoryId != null) {
            Category parent = getCategoryById(parentCategoryId);
            category.setParentCategory(parent);
        }

        try {
            return categoryRepository.save(category);
        } catch (DataIntegrityViolationException e) {
            throw e;
        }
    }

    @Transactional
    public Category updateCategory(Integer id, String categoryName, String description, Integer parentCategoryId) {
        Category category = getCategoryById(id);

        if (categoryName != null && !categoryName.isBlank()) {
            validateCategoryNameUnique(categoryName, id);
            category.setCategoryName(categoryName);
        }

        if (description != null) {
            category.setDescription(description);
        }

        if (parentCategoryId != null) {
            validateParentCategory(parentCategoryId, id, category);
            Category parent = getCategoryById(parentCategoryId);
            category.setParentCategory(parent);
        }

        try {
            return categoryRepository.save(category);
        } catch (DataIntegrityViolationException e) {
            throw e;
        }
    }

    @Transactional
    public void deleteCategory(Integer id) {
        Category category = getCategoryById(id);
        validateCategoryDeletable(id);
        categoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public List<Category> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findAllWithRelations();
        List<Category> rootCategories = allCategories.stream()
                .filter(c -> c.getParentCategory() == null)
                .collect(Collectors.toList());

        rootCategories.forEach(root -> buildCategoryTree(root, allCategories));
        return rootCategories;
    }

    private void validateCategoryNameUnique(String categoryName) {
        if (categoryRepository.findByCategoryName(categoryName).isPresent()) {
            throw new ConflictException(ErrorCode.CATEGORY_NAME_ALREADY_EXISTS,
                    "Category with name '" + categoryName + "' already exists");
        }
    }

    private void validateCategoryNameUnique(String categoryName, Integer excludeId) {
        categoryRepository.findByCategoryName(categoryName)
                .filter(c -> !c.getCategoryId().equals(excludeId))
                .ifPresent(c -> {
                    throw new ConflictException(ErrorCode.CATEGORY_NAME_ALREADY_EXISTS,
                            "Category with name '" + categoryName + "' already exists");
                });
    }

    private void validateParentCategory(Integer parentCategoryId, Integer categoryId, Category category) {
        if (parentCategoryId.equals(categoryId)) {
            throw new ValidationException(ErrorCode.CIRCULAR_DEPENDENCY,
                    "Category cannot be its own parent");
        }

        Category potentialParent = getCategoryById(parentCategoryId);
        if (isAncestor(category, potentialParent)) {
            throw new ValidationException(ErrorCode.CIRCULAR_DEPENDENCY,
                    "Cannot set parent category: this would create a circular dependency");
        }
    }

    private void validateCategoryDeletable(Integer id) {
        long ticketsCount = categoryRepository.countTicketsByCategoryId(id);
        if (ticketsCount > 0) {
            throw new ValidationException(ErrorCode.FOREIGN_KEY_VIOLATION,
                    String.format("Cannot delete category %d: used by %d ticket(s)", id, ticketsCount));
        }

        long articlesCount = categoryRepository.countArticlesByCategoryId(id);
        if (articlesCount > 0) {
            throw new ValidationException(ErrorCode.FOREIGN_KEY_VIOLATION,
                    String.format("Cannot delete category %d: used by %d article(s)", id, articlesCount));
        }

        List<Category> subCategories = categoryRepository.findByParentCategoryId(id);
        if (!subCategories.isEmpty()) {
            throw new ValidationException(ErrorCode.FOREIGN_KEY_VIOLATION,
                    String.format("Cannot delete category %d: has %d subcategory(ies)", id, subCategories.size()));
        }
    }

    private boolean isAncestor(Category category, Category potentialParent) {
        Category current = potentialParent;
        int depth = 0;
        int maxDepth = 100;

        while (current != null && current.getParentCategory() != null && depth < maxDepth) {
            if (current.getParentCategory().getCategoryId().equals(category.getCategoryId())) {
                return true;
            }
            current = current.getParentCategory();
            depth++;
        }
        return false;
    }

    private void buildCategoryTree(Category category, List<Category> allCategories) {
        List<Category> subCategories = allCategories.stream()
                .filter(c -> category.getCategoryId() != null
                        && c.getParentCategory() != null
                        && category.getCategoryId().equals(c.getParentCategory().getCategoryId()))
                .collect(Collectors.toList());

        category.setSubCategories(subCategories);
        subCategories.forEach(sub -> buildCategoryTree(sub, allCategories));
    }
}
