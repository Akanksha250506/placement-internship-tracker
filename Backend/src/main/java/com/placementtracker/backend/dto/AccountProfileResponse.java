package com.placementtracker.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.placementtracker.backend.entity.Role;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AccountProfileResponse(String name, String email, Role role, String token) {
    public AccountProfileResponse(String name, String email, Role role) {
        this(name, email, role, null);
    }
}
