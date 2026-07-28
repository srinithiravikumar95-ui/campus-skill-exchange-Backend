package com.campusskillexchange.controller;

import com.campusskillexchange.model.SkillRequest;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.UserRepository;
import com.campusskillexchange.service.SkillRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
public class SkillRequestController {

    private final SkillRequestService skillRequestService;
    private final UserRepository userRepository;

    public SkillRequestController(
            SkillRequestService skillRequestService,
            UserRepository userRepository) {

        this.skillRequestService = skillRequestService;
        this.userRepository = userRepository;
    }

    // Create a new skill request for the logged-in student
    @PostMapping
    public ResponseEntity<SkillRequest> createRequest(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        // Get logged-in user from JWT
        User user = getLoggedInUser(authentication);

        Long skillId = Long.valueOf(
                request.get("skillId").toString()
        );

        String message = request.get("message").toString();

        return ResponseEntity.ok(
                skillRequestService.createRequest(
                        skillId,
                        user.getId(),
                        message
                )
        );
    }

    // Get all skill requests
    @GetMapping
    public ResponseEntity<List<SkillRequest>> getAllRequests() {

        return ResponseEntity.ok(
                skillRequestService.getAllRequests()
        );
    }

    // Get requests sent by the logged-in student
    @GetMapping("/sent/my")
    public ResponseEntity<List<SkillRequest>> getMySentRequests(
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillRequestService.getSentRequests(
                        user.getId()
                )
        );
    }

    // Get requests received by the logged-in skill owner
    @GetMapping("/received/my")
    public ResponseEntity<List<SkillRequest>> getMyReceivedRequests(
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillRequestService.getReceivedRequests(
                        user.getId()
                )
        );
    }

    // Get requests sent by a particular student
    @GetMapping("/sent/{requesterId}")
    public ResponseEntity<List<SkillRequest>> getSentRequests(
            @PathVariable Long requesterId) {

        return ResponseEntity.ok(
                skillRequestService.getSentRequests(requesterId)
        );
    }

    // Get requests received by a particular skill owner
    @GetMapping("/received/{ownerId}")
    public ResponseEntity<List<SkillRequest>> getReceivedRequests(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                skillRequestService.getReceivedRequests(ownerId)
        );
    }

    // Get request by ID
    @GetMapping("/{id}")
    public ResponseEntity<SkillRequest> getRequestById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                skillRequestService.getRequestById(id)
        );
    }

    // Update request status
    @PutMapping("/{id}/status")
    public ResponseEntity<SkillRequest> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillRequestService.updateStatus(
                        id,
                        status,
                        user.getId()
                )
        );
    }

    // Delete a skill request
    // Delete a skill request securely
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRequest(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        skillRequestService.deleteRequest(
                id,
                user.getId()
        );

        return ResponseEntity.ok(
                "Skill request deleted successfully"
        );
    }

    // Get logged-in user from JWT
    private User getLoggedInUser(
            Authentication authentication) {

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));
    }
}