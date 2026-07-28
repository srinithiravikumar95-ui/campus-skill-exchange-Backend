package com.campusskillexchange.repository;

import com.campusskillexchange.model.SkillRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRequestRepository
        extends JpaRepository<SkillRequest, Long> {

    // Requests sent by a student
    List<SkillRequest> findByRequesterId(Long requesterId);

    // Requests received by a skill owner
    List<SkillRequest> findBySkillOwnerId(Long ownerId);
}