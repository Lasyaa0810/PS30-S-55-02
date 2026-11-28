package com.travello.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.travello.dto.LoginRequest;
import com.travello.dto.LoginResponse;
import com.travello.dto.RegisterRequest;
import com.travello.entity.User;
import com.travello.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }


    // ==========================================
    // Register User
    // ==========================================

    public User register(RegisterRequest request) {

        // Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {

            throw new RuntimeException(
                    "Email already registered");
        }


        // Create new user
        User user = new User();

        user.setName(request.getName());

        user.setEmail(request.getEmail());

        user.setPassword(request.getPassword());


        // ==========================================
        // SET SELECTED ROLE
        // ==========================================

        String role = request.getRole();

        if (role == null || role.trim().isEmpty()) {

            role = "USER";

        } else {

            role = role.trim().toUpperCase();

        }


        // Allow only USER or ADMIN
        if (!role.equals("USER") &&
            !role.equals("ADMIN")) {

            throw new RuntimeException(
                    "Invalid role. Use USER or ADMIN");
        }


        user.setRole(role);


        // Save user
        return userRepository.save(user);
    }


    // ==========================================
    // Login User
    // ==========================================

    public LoginResponse login(LoginRequest request) {

        Optional<User> optionalUser =
                userRepository.findByEmail(request.getEmail());


        // User does not exist
        if (optionalUser.isEmpty()) {

            throw new RuntimeException(
                    "Invalid email or password");
        }


        User user = optionalUser.get();


        // Check password
        if (!user.getPassword()
                .equals(request.getPassword())) {

            throw new RuntimeException(
                    "Invalid email or password");
        }


        // Generate JWT
        String token =
                jwtService.generateToken(user);


        // Return login response
        return new LoginResponse(
                token,
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole());
    }


    // ==========================================
    // Get All Users
    // ==========================================

    public List<User> getAllUsers() {

        return userRepository.findAll();
    }


    // ==========================================
    // Delete User
    // ==========================================

    public void deleteUser(Long userId) {

        if (!userRepository.existsById(userId)) {

            throw new RuntimeException(
                    "User not found");
        }

        userRepository.deleteById(userId);
    }

}