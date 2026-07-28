package com.campusskillexchange.service;

import com.campusskillexchange.model.Skill;
import com.campusskillexchange.model.SkillRequest;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.SkillRepository;
import com.campusskillexchange.repository.SkillRequestRepository;
import com.campusskillexchange.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillRequestService {

    private final SkillRequestRepository skillRequestRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillRequestService(
            SkillRequestRepository skillRequestRepository,
            SkillRepository skillRepository,
            UserRepository userRepository) {

        this.skillRequestRepository = skillRequestRepository;
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    // Create a new skill request
    public SkillRequest createRequest(
            Long skillId,
            Long requesterId,
            String message) {

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found"));

        User requester = userRepository.findById(requesterId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Prevent student from requesting their own skill
        if (skill.getOwner() != null &&
                skill.getOwner().getId().equals(requesterId)) {

            throw new RuntimeException(
                    "You cannot request your own skill"
            );
        }

        SkillRequest skillRequest = new SkillRequest();

        skillRequest.setSkill(skill);
        skillRequest.setRequester(requester);
        skillRequest.setMessage(message);
        skillRequest.setStatus("PENDING");

        return skillRequestRepository.save(skillRequest);
    }

    // Get all skill requests
    public List<SkillRequest> getAllRequests() {

        return skillRequestRepository.findAll();
    }

    // Get skill request by ID
    public SkillRequest getRequestById(Long id) {

        return skillRequestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Skill request not found"
                        ));
    }

    // Get requests sent by a student
    public List<SkillRequest> getSentRequests(
            Long requesterId) {

        return skillRequestRepository
                .findByRequesterId(requesterId);
    }

    // Get requests received by a skill owner
    public List<SkillRequest> getReceivedRequests(
            Long ownerId) {

        return skillRequestRepository
                .findBySkillOwnerId(ownerId);
    }

    // Update request status securely
    public SkillRequest updateStatus(
            Long id,
            String status,
            Long loggedInUserId) {

        SkillRequest skillRequest =
                getRequestById(id);

        // Check whether the skill has an owner
        if (skillRequest.getSkill().getOwner() == null) {

            throw new RuntimeException(
                    "This skill does not have an owner"
            );
        }

        // Only the skill owner can accept or reject
        if (!skillRequest
                .getSkill()
                .getOwner()
                .getId()
                .equals(loggedInUserId)) {

            throw new RuntimeException(
                    "Only the skill owner can update this request"
            );
        }

        // Allow only ACCEPTED or REJECTED
        if (!"ACCEPTED".equalsIgnoreCase(status) &&
                !"REJECTED".equalsIgnoreCase(status)) {

            throw new RuntimeException(
                    "Status must be ACCEPTED or REJECTED"
            );
        }

        skillRequest.setStatus(
                status.toUpperCase()
        );

        return skillRequestRepository.save(
                skillRequest
        );
    }

    // Delete a skill request
    // Delete a skill request securely
    public void deleteRequest(
            Long id,
            Long loggedInUserId) {

        SkillRequest skillRequest = getRequestById(id);

        // Only the student who created the request can delete it
        if (!skillRequest
                .getRequester()
                .getId()
                .equals(loggedInUserId)) {

            throw new RuntimeException(
                    "Only the requester can delete this request"
            );
        }

        skillRequestRepository.delete(skillRequest);
    }
}