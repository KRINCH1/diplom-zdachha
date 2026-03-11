package com.itbook.service;

import com.itbook.model.Course;
import com.itbook.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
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

    public Course saveCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null");
        }
        return courseRepository.save(course);
    }

    public void deleteCourse(long id) {
        courseRepository.deleteById(id);
    }

    public List<Course> getActiveCourses() {
        return courseRepository.findByActive(true);
    }
}