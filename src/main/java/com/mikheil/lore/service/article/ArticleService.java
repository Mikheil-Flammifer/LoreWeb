package com.mikheil.lore.service.article;


import com.mikheil.lore.dto.article.ArticleAddDto;
import com.mikheil.lore.entity.article.Article;
import com.mikheil.lore.repository.article.ArticleRepository;
import com.mikheil.lore.repository.article.category.CategoryRepository;
import com.mikheil.lore.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    public Article findById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + id));
    }

    public Article findBySlug(String slug) {
        return articleRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Article not found with slug: " + slug));
    }

    public Article create(ArticleAddDto dto) {
        // Create new article entity
        Article article = new Article();
        article.setTitle(dto.getArticleTitle());
        article.setSlug(dto.getArticleSlug());
        article.setSummary(dto.getArticleSummary());
        article.setContent(dto.getArticleContent());
        article.setType(dto.getArticleType());
        article.setCreatedAt(Instant.now());
        article.setUpdatedAt(Instant.now());

        // TODO: Set user from authentication context
        // For now, you need to get the current logged-in user
        // User user = userRepository.findById(currentUserId).orElseThrow();
        // article.setUser(user);

        // TODO: Set category if provided in DTO
        // Category category = categoryRepository.findById(categoryId).orElseThrow();
        // article.setCategory(category);

        return articleRepository.save(article);
    }


}
