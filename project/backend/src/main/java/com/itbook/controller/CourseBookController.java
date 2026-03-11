package com.itbook.controller;

import com.itbook.dto.CourseChapterDto;
import com.itbook.dto.CoursePageDto;
import com.itbook.model.CoursePage;
import com.itbook.service.CourseBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/course-book")
@CrossOrigin(origins = "*")
public class CourseBookController {

    @Autowired
    private CourseBookService courseBookService;

    @GetMapping("/courses/{courseId}/chapters")
    public ResponseEntity<?> getChapters(@PathVariable Long courseId) {
        try {
            List<CourseChapterDto> chapters = courseBookService.getChapters(courseId);
            return ResponseEntity.ok(chapters);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/chapters/{chapterId}/pages")
    public ResponseEntity<?> getPages(@PathVariable Long chapterId) {
        try {
            List<CoursePage> pages = courseBookService.getPages(chapterId);
            return ResponseEntity.ok(pages);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/chapters/{chapterId}/pages/{pageNumber}")
    public ResponseEntity<?> getPage(@PathVariable Long chapterId, @PathVariable Integer pageNumber) {
        try {
            CoursePageDto page = courseBookService.getPage(chapterId, pageNumber);
            return ResponseEntity.ok(page);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

