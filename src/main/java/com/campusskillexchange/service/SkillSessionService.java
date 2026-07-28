package com.campusskillexchange.service;

import com.campusskillexchange.model.SkillRequest;
import com.campusskillexchange.model.SkillSession;
import com.campusskillexchange.repository.ReviewRepository;
import com.campusskillexchange.repository.SkillRequestRepository;
import com.campusskillexchange.repository.SkillSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class SkillSessionService {

    private final SkillSessionRepository skillSessionRepository;
    private final SkillRequestRepository skillRequestRepository;
    private final ReviewRepository reviewRepository;

    public SkillSessionService(
            SkillSessionRepository skillSessionRepository,
            SkillRequestRepository skillRequestRepository,
            ReviewRepository reviewRepository) {

        this.skillSessionRepository = skillSessionRepository;
        this.skillRequestRepository = skillRequestRepository;
        this.reviewRepository = reviewRepository;
    }


    // Create a new session
    // Only the skill owner can create a session
    public SkillSession createSession(
            Long requestId,
            LocalDate sessionDate,
            LocalTime sessionTime,
            String mode,
            String meetingDetails,
            Long loggedInUserId) {

        SkillRequest skillRequest =
                skillRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Skill request not found"
                                ));

        // Request must be accepted
        if (!"ACCEPTED".equalsIgnoreCase(
                skillRequest.getStatus())) {

            throw new RuntimeException(
                    "Session can only be created for an accepted request"
            );
        }

        // Check whether skill has an owner
        if (skillRequest.getSkill().getOwner() == null) {

            throw new RuntimeException(
                    "This skill does not have an owner"
            );
        }

        // Only skill owner can create session
        if (!skillRequest
                .getSkill()
                .getOwner()
                .getId()
                .equals(loggedInUserId)) {

            throw new RuntimeException(
                    "Only the skill owner can create a session"
            );
        }

        // Prevent duplicate sessions
        if (skillSessionRepository
                .existsBySkillRequestId(requestId)) {

            throw new RuntimeException(
                    "A session already exists for this skill request"
            );
        }

        SkillSession skillSession =
                new SkillSession();

        skillSession.setSkillRequest(skillRequest);
        skillSession.setSessionDate(sessionDate);
        skillSession.setSessionTime(sessionTime);
        skillSession.setMode(mode);
        skillSession.setMeetingDetails(meetingDetails);
        skillSession.setStatus("SCHEDULED");

        return skillSessionRepository.save(
                skillSession
        );
    }


    // Get all sessions
    public List<SkillSession> getAllSessions() {

        return skillSessionRepository.findAll();
    }


    // Get session by ID
    public SkillSession getSessionById(Long id) {

        return skillSessionRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Session not found"
                        ));
    }


    // Get learning sessions
    public List<SkillSession> getLearningSessions(
            Long requesterId) {

        return skillSessionRepository
                .findBySkillRequestRequesterId(
                        requesterId
                );
    }


    // Get teaching sessions
    public List<SkillSession> getTeachingSessions(
            Long ownerId) {

        return skillSessionRepository
                .findBySkillRequestSkillOwnerId(
                        ownerId
                );
    }


    // Update session status
    // Teacher or learner can update
    public SkillSession updateStatus(
            Long id,
            String status,
            Long loggedInUserId) {

        SkillSession skillSession =
                getSessionById(id);

        if (skillSession
                .getSkillRequest()
                .getSkill()
                .getOwner() == null) {

            throw new RuntimeException(
                    "This skill does not have an owner"
            );
        }

        Long ownerId =
                skillSession
                        .getSkillRequest()
                        .getSkill()
                        .getOwner()
                        .getId();

        Long learnerId =
                skillSession
                        .getSkillRequest()
                        .getRequester()
                        .getId();

        // Only teacher or learner can update
        if (!ownerId.equals(loggedInUserId)
                &&
                !learnerId.equals(loggedInUserId)) {

            throw new RuntimeException(
                    "You are not allowed to update this session"
            );
        }

        skillSession.setStatus(
                status.toUpperCase()
        );

        return skillSessionRepository.save(
                skillSession
        );
    }


    // Delete session securely
    // Teacher or learner can delete
    @Transactional
    public void deleteSession(
            Long id,
            Long loggedInUserId) {

        SkillSession skillSession =
                getSessionById(id);

        if (skillSession
                .getSkillRequest()
                .getSkill()
                .getOwner() == null) {

            throw new RuntimeException(
                    "This skill does not have an owner"
            );
        }

        Long ownerId =
                skillSession
                        .getSkillRequest()
                        .getSkill()
                        .getOwner()
                        .getId();

        Long learnerId =
                skillSession
                        .getSkillRequest()
                        .getRequester()
                        .getId();

        // Only teacher or learner can delete
        if (!ownerId.equals(loggedInUserId)
                &&
                !learnerId.equals(loggedInUserId)) {

            throw new RuntimeException(
                    "You are not allowed to delete this session"
            );
        }

        // Delete connected reviews first
        reviewRepository.deleteBySkillSessionId(id);

        // Delete session
        skillSessionRepository.delete(
                skillSession
        );
    }
}
