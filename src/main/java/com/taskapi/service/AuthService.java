package com.taskapi.service;

import com.taskapi.dto.AuthDto;
import com.taskapi.exception.UserAlreadyExistsException;
import com.taskapi.model.User;
import com.taskapi.repository.UserRepository;
import com.taskapi.security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authManager, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authManager = authManager;
        this.jwtUtils = jwtUtils;
    }

    public AuthDto.TokenResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException(request.getUsername());
        }
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .roles(Set.of("ROLE_USER"))
                .build();
        userRepository.save(user);
        return authenticate(request.getUsername(), request.getPassword(), request.getEmail());
    }

    public AuthDto.TokenResponse login(AuthDto.LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        return authenticate(request.getUsername(), request.getPassword(), user.getEmail());
    }

    private AuthDto.TokenResponse authenticate(String username, String rawPassword, String email) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, rawPassword));
        String token = jwtUtils.generateToken((UserDetails) auth.getPrincipal());
        return AuthDto.TokenResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .username(username)
                .email(email)
                .build();
    }
}
