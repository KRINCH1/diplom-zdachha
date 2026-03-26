package com.itbook.service;

import com.itbook.model.Article;
import com.itbook.model.User;
import com.itbook.repository.ArticleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class ArticleService {

    @Autowired
    private ArticleRepository articleRepository;

    public List<Article> getAllArticles() {
        return articleRepository.findAll();
    }

    public List<Article> getApprovedArticles() {
        return articleRepository.findByApprovedAndActive(true, true);
    }

    public List<Article> getArticlesByCategory(String category) {
        return articleRepository.findByCategory(category);
    }

    public List<Article> getArticlesByAuthor(long authorId) {
        return articleRepository.findByAuthorId(authorId);
    }

    public Optional<Article> getArticleById(long id) {
        return articleRepository.findById(id);
    }

    @Transactional
    public Article saveArticle(Article article) {
        article.setUpdatedAt(LocalDateTime.now());
        log.info("Saving article id={}, title={}", article.getId(), article.getTitle());
        return articleRepository.save(article);
    }

    @Transactional
    public void deleteArticle(long id) {
        log.info("Deleting article id={}", id);
        articleRepository.deleteById(id);
    }

    @Transactional
    public Article createArticle(Article article, User author) {
        article.setAuthor(author);
        article.setApproved(false);
        article.setUpdatedAt(LocalDateTime.now());
        log.info("Creating article for userId={}, title={}", author.getId(), article.getTitle());
        return articleRepository.save(article);
    }
}
