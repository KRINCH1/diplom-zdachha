package com.itbook.service;

import com.itbook.model.Lesson;
import com.itbook.repository.LessonRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    public List<Lesson> getAllLessons() {
        return lessonRepository.findAll();
    }

    public Optional<Lesson> getLessonById(long id) {
        return lessonRepository.findById(id);
    }

    public List<Lesson> getLessonsByCourseId(long courseId) {
        return lessonRepository.findByCourse_Id(courseId);
    }

    public List<Lesson> getActiveLessonsByCourseId(long courseId) {
        return lessonRepository.findByCourse_IdAndActiveTrue(courseId);
    }

    public List<Lesson> getLessonsByCourseIdOrdered(long courseId) {
        return lessonRepository.findByCourse_IdOrderByOrderNumberAsc(courseId);
    }

    @Transactional
    public Lesson saveLesson(Lesson lesson) {
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson must not be null");
        }
        log.info("Saving lesson id={}, title={}", lesson.getId(), lesson.getTitle());
        return lessonRepository.save(lesson);
    }

    @Transactional
    public void deleteLesson(long id) {
        log.info("Deleting lesson id={}", id);
        lessonRepository.deleteById(id);
    }
}
