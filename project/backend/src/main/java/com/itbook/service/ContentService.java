package com.itbook.service;

import com.itbook.model.Article;
import com.itbook.model.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Общий сервис контента — используется в различных контроллерах.
 * Централизованная логика работы с учебными материалами и статьями.
 */
@Service
public class ContentService {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ArticleService articleService;

    public List<Course> getActiveCourses() {
        return courseService.getActiveCourses();
    }

    public List<Article> getApprovedArticles() {
        return articleService.getApprovedArticles();
    }

    public List<Article> getArticlesByCategory(String category) {
        return articleService.getArticlesByCategory(category);
    }
}
