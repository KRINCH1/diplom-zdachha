package com.itbook.service;

import com.itbook.dto.CourseChapterDto;
import com.itbook.dto.CoursePageDto;
import com.itbook.model.Course;
import com.itbook.model.CourseChapter;
import com.itbook.model.CoursePage;
import com.itbook.repository.CourseChapterRepository;
import com.itbook.repository.CoursePageRepository;
import com.itbook.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CourseBookService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseChapterRepository courseChapterRepository;

    @Autowired
    private CoursePageRepository coursePageRepository;

    public List<CourseChapterDto> getChapters(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Курс не найден"));

        List<CourseChapter> chapters = courseChapterRepository.findByCourseOrderByOrderNumberAsc(course);
        return chapters.stream()
                .map(ch -> new CourseChapterDto(
                        ch.getId(),
                        courseId,
                        ch.getOrderNumber(),
                        ch.getTitle(),
                        coursePageRepository.countByChapter(ch)
                ))
                .collect(Collectors.toList());
    }

    public List<CoursePage> getPages(Long chapterId) {
        CourseChapter chapter = courseChapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("Глава не найдена"));
        return coursePageRepository.findByChapterOrderByPageNumberAsc(chapter);
    }

    public CoursePageDto getPage(Long chapterId, Integer pageNumber) {
        CourseChapter chapter = courseChapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("Глава не найдена"));

        CoursePage page = coursePageRepository.findByChapterAndPageNumber(chapter, pageNumber)
                .orElseThrow(() -> new IllegalArgumentException("Страница не найдена"));

        long total = coursePageRepository.countByChapter(chapter);
        return new CoursePageDto(page.getId(), chapterId, pageNumber, page.getTitle(), page.getContent(), total);
    }

    public Optional<Long> getFirstChapterId(Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) return Optional.empty();
        return courseChapterRepository.findByCourseOrderByOrderNumberAsc(course).stream()
                .findFirst()
                .map(CourseChapter::getId);
    }
}

