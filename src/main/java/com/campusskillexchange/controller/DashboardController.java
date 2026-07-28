package com.campusskillexchange.controller;

import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.ReviewRepository;
import com.campusskillexchange.repository.SkillRepository;
import com.campusskillexchange.repository.SkillRequestRepository;
import com.campusskillexchange.repository.SkillSessionRepository;
import com.campusskillexchange.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final SkillRepository skillRepository;
    private final SkillRequestRepository skillRequestRepository;
    private final SkillSessionRepository skillSessionRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public DashboardController(
            SkillRepository skillRepository,
            SkillRequestRepository skillRequestRepository,
            SkillSessionRepository skillSessionRepository,
            ReviewRepository reviewRepository,
            UserRepository userRepository) {

        this.skillRepository = skillRepository;
        this.skillRequestRepository = skillRequestRepository;
        this.skillSessionRepository = skillSessionRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    // Get dashboard summary for the logged-in student
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMyDashboard(
            Authentication authentication) {

        // Get email from JWT authentication
        String email = authentication.getName();

        // Find the logged-in user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Long userId = user.getId();

        Map<String, Object> summary = new LinkedHashMap<>();

        // Basic logged-in user information
        summary.put("userId", user.getId());
        summary.put("name", user.getName());
        summary.put("email", user.getEmail());

        // Dashboard statistics
        summary.put(
                "offeredSkills",
                skillRepository.findByOwnerId(userId).size()
        );

        summary.put(
                "sentRequests",
                skillRequestRepository
                        .findByRequesterId(userId).size()
        );

        summary.put(
                "receivedRequests",
                skillRequestRepository
                        .findBySkillOwnerId(userId).size()
        );

        summary.put(
                "learningSessions",
                skillSessionRepository
                        .findBySkillRequestRequesterId(userId).size()
        );

        summary.put(
                "teachingSessions",
                skillSessionRepository
                        .findBySkillRequestSkillOwnerId(userId).size()
        );

        summary.put(
                "reviewsReceived",
                reviewRepository
                        .findBySkillSessionSkillRequestSkillOwnerId(userId)
                        .size()
        );

        return ResponseEntity.ok(summary);
    }
}