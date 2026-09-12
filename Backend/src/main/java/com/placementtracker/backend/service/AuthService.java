package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.AuthResponse;
import com.placementtracker.backend.dto.LoginRequest;
import com.placementtracker.backend.dto.RegisterRequest;
import com.placementtracker.backend.entity.Role;
import com.placementtracker.backend.entity.Student;
import com.placementtracker.backend.entity.User;
import com.placementtracker.backend.exception.InvalidRequestException;
import com.placementtracker.backend.repository.StudentRepository;
import com.placementtracker.backend.repository.UserRepository;
import com.placementtracker.backend.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, StudentRepository studentRepository,
            PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new InvalidRequestException("Email is already registered");
        }
        Role role = request.role() == null ? Role.STUDENT : request.role();
        User user = new User();
        user.setName(request.name().trim()); user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password())); user.setRole(role);
        userRepository.save(user);
        if (role == Role.STUDENT) {
            Student student = new Student(); student.setUser(user); student.setBlocked(false); studentRepository.save(student);
        }
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        return response(userRepository.findByEmail(email).orElseThrow(() -> new InvalidRequestException("Invalid credentials")));
    }

    private AuthResponse response(User user) {
        return new AuthResponse(jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole()), user.getId(),
                user.getName(), user.getEmail(), user.getRole());
    }
}
