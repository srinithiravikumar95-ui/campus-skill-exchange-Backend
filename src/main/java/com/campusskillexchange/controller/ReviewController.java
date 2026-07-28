package com.campusskillexchange.controller;

import com.campusskillexchange.model.Review;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.UserRepository;
import com.campusskillexchange.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;

    public ReviewController(
            ReviewService reviewService,
            UserRepository userRepository) {

        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }


    // Create a new review securely
    // Only the learner can create a review
    @PostMapping
    public ResponseEntity<Review> createReview(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        Long sessionId = Long.valueOf(
                request.get("sessionId").toString()
        );

        Integer rating = Integer.valueOf(
                request.get("rating").toString()
        );

        String comment =
                request.get("comment").toString();

        return ResponseEntity.ok(
                reviewService.createReview(
                        sessionId,
                        rating,
                        comment,
                        user.getId()
                )
        );
    }


    // Get all reviews
    @GetMapping
    public ResponseEntity<List<Review>>
    getAllReviews() {

        return ResponseEntity.ok(
                reviewService.getAllReviews()
        );
    }


    // Get reviews received by logged-in skill owner
    @GetMapping("/received/my")
    public ResponseEntity<List<Review>>
    getMyReceivedReviews(
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);

        return ResponseEntity.ok(
                reviewService.getReviewsByOwner(
                        user.getId()
                )
        );
    }


    // Get reviews received by a particular skill owner
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Review>>
    getReviewsByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                reviewService.getReviewsByOwner(
                        ownerId
                )
        );
    }


    // Get review by ID
    @GetMapping("/{id}")
    public ResponseEntity<Review>
    getReviewById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reviewService.getReviewById(id)
        );
    }


    // Delete review securely
    // Only the learner who gave the review can delete it
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReview(
            @PathVariable Long id,
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);

        reviewService.deleteReview(
                id,
                user.getId()
        );

        return ResponseEntity.ok(
                "Review deleted successfully"
        );
    }


    // Get logged-in user from JWT
    private User getLoggedInUser(
            Authentication authentication) {

        String email =
                authentication.getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        )
                );
    }
}