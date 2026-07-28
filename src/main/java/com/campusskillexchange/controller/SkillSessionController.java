package com.campusskillexchange.controller;

import com.campusskillexchange.model.SkillSession;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.UserRepository;
import com.campusskillexchange.service.SkillSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class SkillSessionController {

    private final SkillSessionService skillSessionService;
    private final UserRepository userRepository;

    public SkillSessionController(
            SkillSessionService skillSessionService,
            UserRepository userRepository) {

        this.skillSessionService = skillSessionService;
        this.userRepository = userRepository;
    }


    // Create a new session
    @PostMapping
    public ResponseEntity<SkillSession> createSession(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        Long requestId = Long.valueOf(
                request.get("requestId").toString()
        );

        LocalDate sessionDate = LocalDate.parse(
                request.get("sessionDate").toString()
        );

        LocalTime sessionTime = LocalTime.parse(
                request.get("sessionTime").toString()
        );

        String mode =
                request.get("mode").toString();

        String meetingDetails =
                request.get("meetingDetails").toString();

        return ResponseEntity.ok(
                skillSessionService.createSession(
                        requestId,
                        sessionDate,
                        sessionTime,
                        mode,
                        meetingDetails,
                        user.getId()
                )
        );
    }


    // Get all sessions
    @GetMapping
    public ResponseEntity<List<SkillSession>>
    getAllSessions() {

        return ResponseEntity.ok(
                skillSessionService.getAllSessions()
        );
    }


    // Get learning sessions of logged-in student
    @GetMapping("/learning/my")
    public ResponseEntity<List<SkillSession>>
    getMyLearningSessions(
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillSessionService
                        .getLearningSessions(
                                user.getId()
                        )
        );
    }


    // Get teaching sessions of logged-in student
    @GetMapping("/teaching/my")
    public ResponseEntity<List<SkillSession>>
    getMyTeachingSessions(
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillSessionService
                        .getTeachingSessions(
                                user.getId()
                        )
        );
    }


    // Get learning sessions by requester ID
    @GetMapping("/learning/{requesterId}")
    public ResponseEntity<List<SkillSession>>
    getLearningSessions(
            @PathVariable Long requesterId) {

        return ResponseEntity.ok(
                skillSessionService
                        .getLearningSessions(
                                requesterId
                        )
        );
    }


    // Get teaching sessions by owner ID
    @GetMapping("/teaching/{ownerId}")
    public ResponseEntity<List<SkillSession>>
    getTeachingSessions(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                skillSessionService
                        .getTeachingSessions(
                                ownerId
                        )
        );
    }


    // Get session by ID
    @GetMapping("/{id}")
    public ResponseEntity<SkillSession>
    getSessionById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                skillSessionService
                        .getSessionById(id)
        );
    }


    // Update session status securely
    @PutMapping("/{id}/status")
    public ResponseEntity<SkillSession>
    updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillSessionService.updateStatus(
                        id,
                        status,
                        user.getId()
                )
        );
    }


    // Delete session securely
    @DeleteMapping("/{id}")
    public ResponseEntity<String>
    deleteSession(
            @PathVariable Long id,
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);

        skillSessionService.deleteSession(
                id,
                user.getId()
        );

        return ResponseEntity.ok(
                "Session deleted successfully"
        );
    }


    // Get logged-in user using JWT email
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