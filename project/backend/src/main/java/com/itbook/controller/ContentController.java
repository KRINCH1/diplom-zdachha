package com.itbook.controller;

import com.itbook.service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Контроллер использует общий ContentService — вызов сервиса в различных контроллерах.
 */
@RestController
@RequestMapping("/api/content")
@CrossOrigin(origins = "*")
public class ContentController {

    @Autowired
    private ContentService contentService;

    @GetMapping("/feed")
    public ResponseEntity<Map<String, Object>> getFeed() {
        return ResponseEntity.ok(Map.of(
            "courses", contentService.getActiveCourses(),
            "articles", contentService.getApprovedArticles()
        ));
    }
}
