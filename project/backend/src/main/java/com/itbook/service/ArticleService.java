package com.itbook.service;

import com.itbook.model.Article;
import com.itbook.model.User;
import com.itbook.repository.ArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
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

    public Article saveArticle(Article article) {
        article.setUpdatedAt(LocalDateTime.now());
        return articleRepository.save(article);
    }

    public void deleteArticle(long id) {
        articleRepository.deleteById(id);
    }

    public Article createArticle(Article article, User author) {
        article.setAuthor(author);
        article.setApproved(false);
        article.setUpdatedAt(LocalDateTime.now());
        return articleRepository.save(article);
    }
}