package com.campusskillexchange.controller;

import com.campusskillexchange.model.Skill;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.UserRepository;
import com.campusskillexchange.service.SkillService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;
    private final UserRepository userRepository;

    public SkillController(
            SkillService skillService,
            UserRepository userRepository) {

        this.skillService = skillService;
        this.userRepository = userRepository;
    }

    // Add a new skill for the logged-in student
    @PostMapping
    public ResponseEntity<Skill> addSkill(
            @RequestBody Skill skill,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillService.addSkill(
                        skill,
                        user.getId()
                )
        );
    }

    // Get all skills
    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {

        return ResponseEntity.ok(
                skillService.getAllSkills()
        );
    }

    // Get skills offered by the logged-in student
    @GetMapping("/my")
    public ResponseEntity<List<Skill>> getMySkills(
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillService.getSkillsByOwner(
                        user.getId()
                )
        );
    }

    // Search skills by name
    @GetMapping("/search")
    public ResponseEntity<List<Skill>> searchSkills(
            @RequestParam String name) {

        return ResponseEntity.ok(
                skillService.searchSkills(name)
        );
    }

    // Filter skills by category
    @GetMapping("/category")
    public ResponseEntity<List<Skill>> filterByCategory(
            @RequestParam String category) {

        return ResponseEntity.ok(
                skillService.filterByCategory(category)
        );
    }

    // Get skills offered by a particular student
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Skill>> getSkillsByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                skillService.getSkillsByOwner(ownerId)
        );
    }

    // Get skill by ID
    @GetMapping("/{id}")
    public ResponseEntity<Skill> getSkillById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                skillService.getSkillById(id)
        );
    }

    // Update skill - only the owner can update
    @PutMapping("/{id}")
    public ResponseEntity<Skill> updateSkill(
            @PathVariable Long id,
            @RequestBody Skill skill,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        return ResponseEntity.ok(
                skillService.updateSkill(
                        id,
                        skill,
                        user.getId()
                )
        );
    }

    // Delete skill - only the owner can delete
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSkill(
            @PathVariable Long id,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        skillService.deleteSkill(
                id,
                user.getId()
        );

        return ResponseEntity.ok(
                "Skill deleted successfully"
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