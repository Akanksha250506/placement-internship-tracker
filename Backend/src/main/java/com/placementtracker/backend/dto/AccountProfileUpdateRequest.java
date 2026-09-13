package com.placementtracker.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AccountProfileUpdateRequest(
        @NotBlank String name,
        @Email @NotBlank String email) {
}
