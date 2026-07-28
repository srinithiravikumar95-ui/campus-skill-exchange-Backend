package com.campusskillexchange.controller;

import com.campusskillexchange.model.Review;
import com.campusskillexchange.model.Skill;
import com.campusskillexchange.model.SkillSession;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.ReviewRepository;
import com.campusskillexchange.repository.SkillRepository;
import com.campusskillexchange.repository.SkillSessionRepository;
import com.campusskillexchange.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final SkillSessionRepository skillSessionRepository;
    private final ReviewRepository reviewRepository;

    public AdminController(
            UserRepository userRepository,
            SkillRepository skillRepository,
            SkillSessionRepository skillSessionRepository,
            ReviewRepository reviewRepository) {

        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.skillSessionRepository = skillSessionRepository;
        this.reviewRepository = reviewRepository;
    }


    // ==========================================
    // ADMIN DASHBOARD STATISTICS
    // ==========================================

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getDashboardStats() {

        Map<String, Long> stats = Map.of(
                "users", userRepository.count(),
                "skills", skillRepository.count(),
                "sessions", skillSessionRepository.count(),
                "reviews", reviewRepository.count()
        );

        return ResponseEntity.ok(stats);
    }


    // ==========================================
    // USERS
    // ==========================================

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {

        return ResponseEntity.ok(
                userRepository.findAll()
        );
    }


    // ==========================================
    // SKILLS
    // ==========================================

    @GetMapping("/skills")
    public ResponseEntity<List<Skill>> getAllSkills() {

        return ResponseEntity.ok(
                skillRepository.findAll()
        );
    }


    // ==========================================
    // SESSIONS
    // ==========================================

    @GetMapping("/sessions")
    public ResponseEntity<List<SkillSession>> getAllSessions() {

        return ResponseEntity.ok(
                skillSessionRepository.findAll()
        );
    }


    // ==========================================
    // REVIEWS
    // ==========================================

    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> getAllReviews() {

        return ResponseEntity.ok(
                reviewRepository.findAll()
        );
    }
}