package com.itbook.repository;

import com.itbook.model.Course;
import com.itbook.model.CourseChapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseChapterRepository extends JpaRepository<CourseChapter, Long> {
    List<CourseChapter> findByCourseOrderByOrderNumberAsc(Course course);
    Optional<CourseChapter> findByCourseAndOrderNumber(Course course, Integer orderNumber);
}

