package com.itbook.controller;

import com.itbook.model.Review;
import com.itbook.model.User;
import com.itbook.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long id) {
        return reviewService.getReviewById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Review>> getReviewsByCourseId(@PathVariable Long courseId) {
        return ResponseEntity.ok(reviewService.getReviewsByCourseId(courseId));
    }

    @GetMapping("/course/{courseId}/approved")
    public ResponseEntity<List<Review>> getApprovedReviewsByCourseId(@PathVariable Long courseId) {
        return ResponseEntity.ok(reviewService.getApprovedReviewsByCourseId(courseId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getReviewsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getReviewsByUserId(userId));
    }

    @GetMapping("/course/{courseId}/average-rating")
    public ResponseEntity<Double> getAverageRatingByCourseId(@PathVariable Long courseId) {
        Double rating = reviewService.getAverageRatingByCourseId(courseId);
        return rating != null ? ResponseEntity.ok(rating) : ResponseEntity.notFound().build();
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Review> createReview(@Valid @RequestBody Review review,
                                               @AuthenticationPrincipal User currentUser) {
        review.setUser(currentUser);
        return ResponseEntity.ok(reviewService.saveReview(review));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Review> updateReview(@PathVariable Long id,
                                               @Valid @RequestBody Review review,
                                               @AuthenticationPrincipal User currentUser) {
        return reviewService.getReviewById(id)
                .map(existingReview -> {
                    validateOwnershipOrPrivilegedRole(existingReview.getUser(), currentUser);
                    review.setId(id);
                    review.setUser(existingReview.getUser());
                    return ResponseEntity.ok(reviewService.saveReview(review));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id,
                                             @AuthenticationPrincipal User currentUser) {
        return reviewService.getReviewById(id)
                .map(review -> {
                    validateOwnershipOrPrivilegedRole(review.getUser(), currentUser);
                    reviewService.deleteReview(id);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private void validateOwnershipOrPrivilegedRole(User owner, User currentUser) {
        if (currentUser == null) {
            throw new AccessDeniedException("Недостаточно прав");
        }
        boolean privileged = currentUser.getRole() != null && "ADMIN".equals(currentUser.getRole().name());
        boolean ownerMatch = owner != null && owner.getId() != null && owner.getId().equals(currentUser.getId());
        if (!privileged && !ownerMatch) {
            throw new AccessDeniedException("Можно изменять только свои отзывы");
        }
    }
}
