package com.example.helpdesk.domain.article.service;

import com.example.helpdesk.domain.article.dto.ArticleResponse;
import com.example.helpdesk.domain.article.entity.Article;
import com.example.helpdesk.domain.article.mapper.ArticleMapper;
import com.example.helpdesk.domain.article.repository.ArticleRepository;
import com.example.helpdesk.domain.category.entity.Category;
import com.example.helpdesk.domain.category.repository.CategoryRepository;
import com.example.helpdesk.domain.user.repository.UserRepository;
import com.example.helpdesk.exception.util.EntityNotFoundExceptionHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleMapper articleMapper;

    @Transactional(readOnly = true)
    public Page<ArticleResponse> getAllArticles(Pageable pageable) {
        return articleRepository.findAll(pageable)
                .map(articleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ArticleResponse> getPublishedArticles(Pageable pageable) {
        return articleRepository.findByIsPublishedTrue(pageable)
                .map(articleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ArticleResponse getArticleById(Integer id) {
        Article article = EntityNotFoundExceptionHelper.findByIdOrThrow(
                articleRepository, id, "Article");
        return articleMapper.toResponse(article);
    }

    @Transactional
    public ArticleResponse createArticle(String title, String content, Integer authorId, 
                                         Boolean isPublished, List<Integer> categoryIds) {
        var author = EntityNotFoundExceptionHelper.findByIdOrThrow(
                userRepository, authorId, "User");

        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setAuthor(author);
        article.setIsPublished(isPublished != null ? isPublished : false);

        if (categoryIds != null && !categoryIds.isEmpty()) {
            List<Category> categories = categoryIds.stream()
                    .map(categoryId -> EntityNotFoundExceptionHelper.findByIdOrThrow(
                            categoryRepository, categoryId, "Category"))
                    .collect(Collectors.toList());
            article.setCategories(categories);
        }

        article = articleRepository.save(article);
        return articleMapper.toResponse(article);
    }

    @Transactional
    public ArticleResponse updateArticle(Integer id, String title, String content, 
                                         Boolean isPublished, List<Integer> categoryIds) {
        Article article = EntityNotFoundExceptionHelper.findByIdOrThrow(
                articleRepository, id, "Article");

        if (title != null && !title.isBlank()) {
            article.setTitle(title);
        }

        if (content != null && !content.isBlank()) {
            article.setContent(content);
        }

        if (isPublished != null) {
            article.setIsPublished(isPublished);
        }

        if (categoryIds != null) {
            List<Category> categories = categoryIds.stream()
                    .map(categoryId -> EntityNotFoundExceptionHelper.findByIdOrThrow(
                            categoryRepository, categoryId, "Category"))
                    .collect(Collectors.toList());
            article.setCategories(categories);
        }

        article = articleRepository.save(article);
        return articleMapper.toResponse(article);
    }

    @Transactional
    public void deleteArticle(Integer id) {
        EntityNotFoundExceptionHelper.existsOrThrow(articleRepository, id, "Article");
        articleRepository.deleteById(id);
    }

    @Transactional
    public ArticleResponse incrementViewCount(Integer id) {
        Article article = EntityNotFoundExceptionHelper.findByIdOrThrow(
                articleRepository, id, "Article");
        article.setViewCount(article.getViewCount() + 1);
        article = articleRepository.save(article);
        return articleMapper.toResponse(article);
    }

    @Transactional(readOnly = true)
    public Page<ArticleResponse> searchArticles(String searchTerm, Pageable pageable) {
        return articleRepository.searchByTitleOrContent(searchTerm, pageable)
                .map(articleMapper::toResponse);
    }
}

