package com.itbook.service;

import com.itbook.model.Lesson;
import com.itbook.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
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

    public Lesson saveLesson(Lesson lesson) {
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson must not be null");
        }
        return lessonRepository.save(lesson);
    }

    public void deleteLesson(long id) {
        lessonRepository.deleteById(id);
    }
}