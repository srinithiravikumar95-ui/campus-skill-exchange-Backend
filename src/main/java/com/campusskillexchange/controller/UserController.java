package com.campusskillexchange.controller;

import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }


    // Get all registered users
    @GetMapping
    public ResponseEntity<List<User>>
    getAllUsers() {

        return ResponseEntity.ok(
                userRepository.findAll()
        );
    }


    // Get logged-in user's profile
    @GetMapping("/me")
    public ResponseEntity<User> getMyProfile(
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);

        return ResponseEntity.ok(user);
    }


    // Update logged-in user's profile
    @PutMapping("/me")
    public ResponseEntity<User> updateMyProfile(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        User user =
                getLoggedInUser(authentication);


        // Update name
        if (
                request.containsKey("name") &&
                        request.get("name") != null
        ) {

            user.setName(
                    request.get("name")
                            .toString()
                            .trim()
            );
        }


        // Update department
        if (
                request.containsKey("department") &&
                        request.get("department") != null
        ) {

            user.setDepartment(
                    request.get("department")
                            .toString()
                            .trim()
            );
        }


        // Update year
        if (
                request.containsKey("year") &&
                        request.get("year") != null
        ) {

            user.setYear(
                    request.get("year")
                            .toString()
            );
        }


        User updatedUser =
                userRepository.save(user);


        return ResponseEntity.ok(
                updatedUser
        );
    }


    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(
            @PathVariable Long id) {

        User user =
                userRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                )
                        );

        return ResponseEntity.ok(user);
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