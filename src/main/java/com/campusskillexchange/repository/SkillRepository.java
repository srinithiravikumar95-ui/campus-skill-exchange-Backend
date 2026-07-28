package com.campusskillexchange.repository;

import com.campusskillexchange.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // Search skills by skill name
    List<Skill> findBySkillNameContainingIgnoreCase(String skillName);

    // Filter skills by category
    List<Skill> findByCategoryIgnoreCase(String category);

    // Get all skills offered by a particular student
    List<Skill> findByOwnerId(Long ownerId);
}