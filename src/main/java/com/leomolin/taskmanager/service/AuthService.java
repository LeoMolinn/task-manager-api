package com.leomolin.taskmanager.service;

import com.leomolin.taskmanager.dto.auth.AuthResponse;
import com.leomolin.taskmanager.dto.auth.LoginRequest;
import com.leomolin.taskmanager.dto.auth.RegisterRequest;
import com.leomolin.taskmanager.exception.EmailAlreadyExistsException;
import com.leomolin.taskmanager.model.User;
import com.leomolin.taskmanager.repository.UserRepository;
import com.leomolin.taskmanager.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles user registration and login, issuing JWTs on success.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Registers a new user with a BCrypt-hashed password and returns a fresh JWT.
     *
     * @throws EmailAlreadyExistsException if the email is already registered
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);

        String token = jwtService.generateToken(toUserDetails(saved));
        return AuthResponse.of(token, jwtService.getExpirationSeconds(), saved.getEmail(), saved.getName());
    }

    /**
     * Authenticates the given credentials and returns a fresh JWT.
     *
     * @throws org.springframework.security.core.AuthenticationException if credentials are invalid
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(); // Guaranteed present after successful authentication.

        String token = jwtService.generateToken(toUserDetails(user));
        return AuthResponse.of(token, jwtService.getExpirationSeconds(), user.getEmail(), user.getName());
    }

    private UserDetails toUserDetails(User user) {
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(java.util.Collections.emptyList())
                .build();
    }
}
