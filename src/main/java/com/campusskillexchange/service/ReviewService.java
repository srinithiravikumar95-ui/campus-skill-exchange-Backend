package com.campusskillexchange.service;

import com.campusskillexchange.model.Review;
import com.campusskillexchange.model.SkillSession;
import com.campusskillexchange.repository.ReviewRepository;
import com.campusskillexchange.repository.SkillSessionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SkillSessionRepository skillSessionRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            SkillSessionRepository skillSessionRepository) {

        this.reviewRepository = reviewRepository;
        this.skillSessionRepository = skillSessionRepository;
    }


    // Create a new review securely
    // Only the learner can review the completed session
    public Review createReview(
            Long sessionId,
            Integer rating,
            String comment,
            Long loggedInUserId) {

        SkillSession skillSession =
                skillSessionRepository.findById(sessionId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Session not found"
                                ));

        // Get the learner/requester ID
        Long learnerId =
                skillSession
                        .getSkillRequest()
                        .getRequester()
                        .getId();

        // Only the learner can give the review
        if (!learnerId.equals(loggedInUserId)) {

            throw new RuntimeException(
                    "Only the learner can review this session"
            );
        }

        // Review can only be given after session completion
        if (!"COMPLETED".equalsIgnoreCase(
                skillSession.getStatus())) {

            throw new RuntimeException(
                    "Review can only be given after session completion"
            );
        }

        // Prevent duplicate reviews
        if (reviewRepository
                .existsBySkillSessionId(sessionId)) {

            throw new RuntimeException(
                    "A review already exists for this session"
            );
        }

        // Rating must be between 1 and 5
        if (rating < 1 || rating > 5) {

            throw new RuntimeException(
                    "Rating must be between 1 and 5"
            );
        }

        Review review = new Review();

        review.setSkillSession(skillSession);
        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }


    // Get all reviews
    public List<Review> getAllReviews() {

        return reviewRepository.findAll();
    }


    // Get review by ID
    public Review getReviewById(Long id) {

        return reviewRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Review not found"
                        ));
    }


    // Get reviews received by a skill owner
    public List<Review> getReviewsByOwner(
            Long ownerId) {

        return reviewRepository
                .findBySkillSessionSkillRequestSkillOwnerId(
                        ownerId
                );
    }


    // Delete review securely
    // Only the learner who gave the review can delete it
    public void deleteReview(
            Long id,
            Long loggedInUserId) {

        Review review = getReviewById(id);

        Long learnerId =
                review
                        .getSkillSession()
                        .getSkillRequest()
                        .getRequester()
                        .getId();

        if (!learnerId.equals(loggedInUserId)) {

            throw new RuntimeException(
                    "Only the learner can delete this review"
            );
        }

        reviewRepository.delete(review);
    }
}