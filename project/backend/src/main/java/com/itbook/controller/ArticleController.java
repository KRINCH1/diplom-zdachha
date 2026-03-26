package com.itbook.controller;

import com.itbook.model.Article;
import com.itbook.model.User;
import com.itbook.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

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
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Article> createArticle(@Valid @RequestBody Article article,
                                                 @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(articleService.createArticle(article, currentUser));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Article> updateArticle(@PathVariable Long id,
                                                 @Valid @RequestBody Article article,
                                                 @AuthenticationPrincipal User currentUser) {
        return articleService.getArticleById(id)
                .map(existing -> {
                    validateOwnershipOrPrivilegedRole(existing.getAuthor(), currentUser);
                    article.setId(id);
                    article.setAuthor(existing.getAuthor());
                    article.setCreatedAt(existing.getCreatedAt());
                    return ResponseEntity.ok(articleService.saveArticle(article));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ResponseEntity<Article> approveArticle(@PathVariable Long id) {
        return articleService.getArticleById(id)
                .map(article -> {
                    article.setApproved(true);
                    return ResponseEntity.ok(articleService.saveArticle(article));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id,
                                              @AuthenticationPrincipal User currentUser) {
        return articleService.getArticleById(id)
                .map(article -> {
                    validateOwnershipOrPrivilegedRole(article.getAuthor(), currentUser);
                    articleService.deleteArticle(id);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private void validateOwnershipOrPrivilegedRole(User owner, User currentUser) {
        if (currentUser == null) {
            throw new AccessDeniedException("Недостаточно прав");
        }
        boolean privileged = currentUser.getRole() != null &&
                ("ADMIN".equals(currentUser.getRole().name()) || "TEACHER".equals(currentUser.getRole().name()));
        boolean ownerMatch = owner != null && owner.getId() != null && owner.getId().equals(currentUser.getId());
        if (!privileged && !ownerMatch) {
            throw new AccessDeniedException("Можно изменять только свои материалы");
        }
    }
}
