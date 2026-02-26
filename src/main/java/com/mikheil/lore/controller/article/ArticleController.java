package com.mikheil.lore.controller.article;

import com.mikheil.lore.dto.article.ArticleAddDto;
import com.mikheil.lore.entity.article.Article;
import com.mikheil.lore.service.article.ArticleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    @Autowired
    private ArticleService articleService;

    @PostMapping
    public ResponseEntity<Article> createArticle(@Valid @RequestBody ArticleAddDto articleAddDto) {
        Article createdArticle = articleService.create(articleAddDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdArticle);
    }

    @GetMapping(value = "article/{articleId}")
    public ResponseEntity<Article> getArticle(@PathVariable Long articleId){
        return ResponseEntity.ok(articleService.findById(articleId));
    }
}
