package com.campusskillexchange.repository;

import com.campusskillexchange.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Check whether a review already exists for a session
    boolean existsBySkillSessionId(Long sessionId);

    // Get reviews received by skill owner
    List<Review> findBySkillSessionSkillRequestSkillOwnerId(
            Long ownerId
    );

    // Delete reviews before deleting session
    void deleteBySkillSessionId(Long sessionId);
}