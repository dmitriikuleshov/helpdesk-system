package com.example.helpdesk.domain.article.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleResponse {
    
    private Integer articleId;
    private String title;
    private String content;
    private Integer authorId;
    private String authorEmail;
    private String authorName;
    private Boolean isPublished;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Integer> categoryIds;
}

