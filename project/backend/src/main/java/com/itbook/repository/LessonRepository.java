package com.itbook.repository;

import com.itbook.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByCourse_Id(Long courseId);
    List<Lesson> findByCourse_IdAndActiveTrue(Long courseId);
    List<Lesson> findByCourse_IdOrderByOrderNumberAsc(Long courseId);
    Optional<Lesson> findByCourse_IdAndOrderNumber(Long courseId, Integer orderNumber);
} 