package com.example.em_project.service;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.em_project.dto.LoginRequest;
import com.example.em_project.dto.LoginResponse;
import com.example.em_project.dto.RegisterRequest;
import com.example.em_project.entity.User;
import com.example.em_project.exception.DuplicateResourceException;
import com.example.em_project.exception.EmployeeValidationException;
import com.example.em_project.repository.UserRepository;
import com.example.em_project.security.JwtUtil;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    public String register(RegisterRequest request) {
        // 1. Password match check
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new EmployeeValidationException("Password and confirm password do not match");
        }

        // 2. Email already exists check
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        // 3. Contact already exists check
        if (userRepository.existsByContact(request.getContact())) {
            throw new DuplicateResourceException("Contact number already exists");
        }

        // 4. Mapping DTO to Entity
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setContact(request.getContact());
        user.setAlternativeContact(request.getAlternativeContact());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // FIX: 'role' set karna zaroori hai warna SQL null error aayega
        user.setRole(request.getRole()); 

        userRepository.save(user);
        return "User registered successfully";
    }

    public LoginResponse login(LoginRequest request) {
        // 1. Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. Load user from database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3. Create custom claims for JWT Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("firstName", user.getFirstName());
        claims.put("lastName", user.getLastName());
        
        // Role claim add karna taaki Dashboard handle ho sake
        claims.put("role", user.getRole()); 

        // 4. Create Spring Security UserDetails
        org.springframework.security.core.userdetails.User userDetails =
                new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPassword(),
                        new ArrayList<>() // Authorities list
                );

        // 5. Generate JWT Token
        String token = jwtUtil.generateToken(claims, userDetails);

        // 6. Return standard response
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setType("Bearer");
        response.setExpiresIn(3600L); // 1 Hour validity
        response.setEmail(user.getEmail());

        return response;
    }
}