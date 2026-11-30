package com.mercy.banking.service;

import com.mercy.banking.dto.*;
import com.mercy.banking.model.*;
import com.mercy.banking.repository.UserRepository;
import com.mercy.banking.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder,
                       AuthenticationManager authManager, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        User user = User.builder()
                .name(request.name())
                .email(request.email().toLowerCase())
                .password(encoder.encode(request.password()))
                .role(Role.USER)
                .build();
        users.save(user);
        var details = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail()).password(user.getPassword())
                .roles(user.getRole().name()).build();
        return new AuthResponse(jwtService.generateToken(details), user.getName(), user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email().toLowerCase(), request.password()));
        User user = users.findByEmail(request.email().toLowerCase()).orElseThrow();
        var details = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail()).password(user.getPassword())
                .roles(user.getRole().name()).build();
        return new AuthResponse(jwtService.generateToken(details), user.getName(), user.getEmail());
    }
}
