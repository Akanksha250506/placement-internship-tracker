package com.placementtracker.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record CompanyRequest(
        @NotBlank String name,
        String description,
        @NotBlank String industry,
        String website) {
}
