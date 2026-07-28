package com.campusskillexchange.repository;

import com.campusskillexchange.model.SkillSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillSessionRepository
        extends JpaRepository<SkillSession, Long> {

    // Check whether a session already exists for a skill request
    boolean existsBySkillRequestId(Long requestId);

    // Get sessions where the student is the requester
    List<SkillSession>
    findBySkillRequestRequesterId(Long requesterId);

    // Get sessions where the student is the skill owner
    List<SkillSession>
    findBySkillRequestSkillOwnerId(Long ownerId);
}