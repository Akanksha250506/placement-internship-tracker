package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.AccountProfileResponse;
import com.placementtracker.backend.dto.AccountProfileUpdateRequest;
import com.placementtracker.backend.dto.ChangePasswordRequest;
import com.placementtracker.backend.entity.User;
import com.placementtracker.backend.exception.ConflictException;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.exception.UnauthorizedException;
import com.placementtracker.backend.repository.UserRepository;
import com.placementtracker.backend.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AccountService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AccountProfileResponse getProfile(String email) {
        User user = currentUser(email);
        return new AccountProfileResponse(user.getName(), user.getEmail(), user.getRole());
    }

    public AccountProfileResponse updateProfile(String email, AccountProfileUpdateRequest request) {
        User user = currentUser(email);
        String newEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailAndIdNot(newEmail, user.getId())) {
            throw new ConflictException("Email is already taken");
        }
        user.setName(request.name().trim());
        user.setEmail(newEmail);
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AccountProfileResponse(user.getName(), user.getEmail(), user.getRole(), token);
    }

    public void changePassword(String email, ChangePasswordRequest request) {
        User user = currentUser(email);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

}
