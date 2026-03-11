package com.itbook.controller;

import com.itbook.model.Article;
import com.itbook.model.User;
import com.itbook.service.ArticleService;
import com.itbook.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<Article>> getAllArticles() {
        return ResponseEntity.ok(articleService.getAllArticles());
    }

    @GetMapping("/approved")
    public ResponseEntity<List<Article>> getApprovedArticles() {
        return ResponseEntity.ok(articleService.getApprovedArticles());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Article>> getArticlesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(articleService.getArticlesByCategory(category));
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<Article>> getArticlesByAuthor(@PathVariable Long authorId) {
        return ResponseEntity.ok(articleService.getArticlesByAuthor(authorId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Article> getArticleById(@PathVariable Long id) {
        return articleService.getArticleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createArticle(@RequestBody Article article, @RequestParam(required = false) Long authorId) {
        if (authorId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "authorId обязателен"));
        }
        User author = userService.getUserById(authorId).orElse(null);
        if (author == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Пользователь не найден"));
        }
        Article saved = articleService.createArticle(article, author);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Article> updateArticle(@PathVariable Long id, @RequestBody Article article) {
        return articleService.getArticleById(id)
                .map(existing -> {
                    article.setId(id);
                    article.setAuthor(existing.getAuthor());
                    article.setCreatedAt(existing.getCreatedAt());
                    return ResponseEntity.ok(articleService.saveArticle(article));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<Article> approveArticle(@PathVariable Long id) {
        return articleService.getArticleById(id)
                .map(article -> {
                    article.setApproved(true);
                    return ResponseEntity.ok(articleService.saveArticle(article));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id) {
        return articleService.getArticleById(id)
                .map(article -> {
                    articleService.deleteArticle(id);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
