package com.campusskillexchange.service;

import com.campusskillexchange.dto.LoginRequest;
import com.campusskillexchange.dto.RegisterRequest;
import com.campusskillexchange.model.Role;
import com.campusskillexchange.model.User;
import com.campusskillexchange.repository.UserRepository;
import com.campusskillexchange.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Registration
    public User register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {

            throw new RuntimeException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        user.setDepartment(request.getDepartment());
        user.setYear(request.getYear());
        user.setRole(Role.STUDENT);

        return userRepository.save(user);
    }

    // Login and generate JWT token
    public String login(LoginRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invalid email"
                        ));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new RuntimeException(
                    "Invalid password"
            );
        }

        // Generate JWT token
        return jwtService.generateToken(
                user.getEmail()
        );
    }
}