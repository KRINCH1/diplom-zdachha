package com.itbook;

import com.itbook.service.ContentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ContentServiceTest {

    @Autowired
    private ContentService contentService;

    @Test
    void getActiveCourses() {
        var courses = contentService.getActiveCourses();
        assertThat(courses).isNotNull();
    }

    @Test
    void getApprovedArticles() {
        var articles = contentService.getApprovedArticles();
        assertThat(articles).isNotNull();
    }
}
