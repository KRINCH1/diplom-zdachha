package com.itbook.service;

import com.itbook.model.Review;
import com.itbook.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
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

    public Review saveReview(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review must not be null");
        }
        return reviewRepository.save(review);
    }

    public void deleteReview(long id) {
        reviewRepository.deleteById(id);
    }
}