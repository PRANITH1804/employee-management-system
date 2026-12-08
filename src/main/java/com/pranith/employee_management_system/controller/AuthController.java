package com.pranith.employee_management_system.controller;

import com.pranith.employee_management_system.dto.AuthRequest;
import com.pranith.employee_management_system.dto.AuthResponse;
import com.pranith.employee_management_system.dto.UserResponse;
import com.pranith.employee_management_system.exception.DuplicateUsernameException;
import com.pranith.employee_management_system.exception.InvalidCredentialsException;
import com.pranith.employee_management_system.model.AppUser;
import com.pranith.employee_management_system.repository.UserRepository;
import com.pranith.employee_management_system.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody AuthRequest request) {
        if (users.existsByUsername(request.username())) {
            throw new DuplicateUsernameException("Username already taken: " + request.username());
        }
        AppUser saved = users.save(
                new AppUser(request.username(), passwordEncoder.encode(request.password()), "USER"));
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(saved.getUsername(), saved.getRole()));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        AppUser user = users.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }
        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return new AuthResponse(token, user.getUsername(), user.getRole());
    }
}