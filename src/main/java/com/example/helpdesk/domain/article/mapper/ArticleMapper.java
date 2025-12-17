package com.example.helpdesk.domain.article.mapper;

import com.example.helpdesk.domain.article.dto.ArticleResponse;
import com.example.helpdesk.domain.article.entity.Article;
import com.example.helpdesk.domain.category.entity.Category;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;


@Component
public class ArticleMapper {
    
    public ArticleResponse toResponse(Article article) {
        if (article == null) {
            return null;
        }
        
        ArticleResponse response = new ArticleResponse();
        response.setArticleId(article.getArticleId());
        response.setTitle(article.getTitle());
        response.setContent(article.getContent());
        response.setIsPublished(article.getIsPublished());
        response.setViewCount(article.getViewCount());
        response.setCreatedAt(article.getCreatedAt());
        response.setUpdatedAt(article.getUpdatedAt());
        
        if (article.getAuthor() != null) {
            response.setAuthorId(article.getAuthor().getUserId());
            response.setAuthorEmail(article.getAuthor().getEmail());
            response.setAuthorName(
                    article.getAuthor().getFirstName() + " " + article.getAuthor().getLastName()
            );
        }
        
        if (article.getCategories() != null) {
            response.setCategoryIds(
                    article.getCategories().stream()
                            .map(Category::getCategoryId)
                            .collect(Collectors.toList())
            );
        }
        
        return response;
    }
}

