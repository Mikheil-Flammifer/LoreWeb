package com.mikheil.lore.repository.article;

import com.mikheil.lore.entity.article.Article;
import com.mikheil.lore.entity.article.category.Category;
import com.mikheil.lore.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    Optional<Article> findBySlug(String slug);

    List<Article> findByIsFeaturedTrue();

    List<Article> findByType(String type);

    List<Article> findByCategory(Category category);

    List<Article> findByUser(User user);

    boolean existsByTitle(String title);

    boolean existsBySlug(String slug);
}