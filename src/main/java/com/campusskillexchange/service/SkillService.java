package com.campusskillexchange.service;

import com.campusskillexchange.model.Skill;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.SkillRepository;
import com.campusskillexchange.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillService(
            SkillRepository skillRepository,
            UserRepository userRepository) {

        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    // Add a new skill and assign it to a student
    public Skill addSkill(
            Skill skill,
            Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        skill.setOwner(owner);

        return skillRepository.save(skill);
    }

    // Get all skills
    public List<Skill> getAllSkills() {

        return skillRepository.findAll();
    }

    // Get a skill by ID
    public Skill getSkillById(Long id) {

        return skillRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Skill not found"));
    }

    // Get skills offered by a particular student
    public List<Skill> getSkillsByOwner(
            Long ownerId) {

        return skillRepository.findByOwnerId(ownerId);
    }

    // Search skills by name
    public List<Skill> searchSkills(
            String skillName) {

        return skillRepository
                .findBySkillNameContainingIgnoreCase(skillName);
    }

    // Filter skills by category
    public List<Skill> filterByCategory(
            String category) {

        return skillRepository
                .findByCategoryIgnoreCase(category);
    }

    // Update a skill securely
    public Skill updateSkill(
            Long id,
            Skill updatedSkill,
            Long loggedInUserId) {

        Skill existingSkill = getSkillById(id);

        // Check whether skill has an owner
        if (existingSkill.getOwner() == null) {

            throw new RuntimeException(
                    "This skill does not have an owner"
            );
        }

        // Only the owner can update the skill
        if (!existingSkill
                .getOwner()
                .getId()
                .equals(loggedInUserId)) {

            throw new RuntimeException(
                    "Only the skill owner can update this skill"
            );
        }

        existingSkill.setSkillName(
                updatedSkill.getSkillName()
        );

        existingSkill.setDescription(
                updatedSkill.getDescription()
        );

        existingSkill.setCategory(
                updatedSkill.getCategory()
        );

        return skillRepository.save(existingSkill);
    }

    // Delete a skill securely
    public void deleteSkill(
            Long id,
            Long loggedInUserId) {

        Skill skill = getSkillById(id);

        // Check whether skill has an owner
        if (skill.getOwner() == null) {

            throw new RuntimeException(
                    "This skill does not have an owner"
            );
        }

        // Only the owner can delete the skill
        if (!skill
                .getOwner()
                .getId()
                .equals(loggedInUserId)) {

            throw new RuntimeException(
                    "Only the skill owner can delete this skill"
            );
        }

        skillRepository.delete(skill);
    }
}