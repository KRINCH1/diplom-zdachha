package com.itbook.service;

import com.itbook.model.Review;
import com.itbook.repository.ReviewRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional(readOnly = true)
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Optional<Review> getReviewById(long id) {
        return reviewRepository.findById(id);
    }

    public List<Review> getReviewsByCourseId(long courseId) {
        return reviewRepository.findByCourseId(courseId);
    }

    public List<Review> getApprovedReviewsByCourseId(long courseId) {
        return reviewRepository.findByCourseIdAndApprovedTrue(courseId);
    }

    public List<Review> getReviewsByUserId(long userId) {
        return reviewRepository.findByUserId(userId);
    }

    public Double getAverageRatingByCourseId(long courseId) {
        return reviewRepository.findAverageRatingByCourseId(courseId);
    }

    @Transactional
    public Review saveReview(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review must not be null");
        }
        log.info("Saving review id={}, courseId={}", review.getId(),
                review.getCourse() != null ? review.getCourse().getId() : null);
        return reviewRepository.save(review);
    }

    @Transactional
    public void deleteReview(long id) {
        log.info("Deleting review id={}", id);
        reviewRepository.deleteById(id);
    }
}
