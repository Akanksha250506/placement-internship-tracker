package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.Role;

public record AuthResponse(String token, Long id, String name, String email, Role role) {
}
