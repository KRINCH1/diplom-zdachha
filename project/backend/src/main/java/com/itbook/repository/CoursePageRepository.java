package com.itbook.repository;

import com.itbook.model.CourseChapter;
import com.itbook.model.CoursePage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CoursePageRepository extends JpaRepository<CoursePage, Long> {
    List<CoursePage> findByChapterOrderByPageNumberAsc(CourseChapter chapter);
    Optional<CoursePage> findByChapterAndPageNumber(CourseChapter chapter, Integer pageNumber);
    long countByChapter(CourseChapter chapter);
}

