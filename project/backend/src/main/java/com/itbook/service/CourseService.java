package com.itbook.service;

import com.itbook.model.Course;
import com.itbook.repository.CourseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Optional<Course> getCourseById(long id) {
        return courseRepository.findById(id);
    }

    public List<Course> getCoursesByCategory(String category) {
        return courseRepository.findByCategory(category);
    }

    @Transactional
    public Course saveCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null");
        }
        log.info("Saving course id={}, title={}", course.getId(), course.getTitle());
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(long id) {
        log.info("Deleting course id={}", id);
        courseRepository.deleteById(id);
    }

    public List<Course> getActiveCourses() {
        return courseRepository.findByActive(true);
    }
}
