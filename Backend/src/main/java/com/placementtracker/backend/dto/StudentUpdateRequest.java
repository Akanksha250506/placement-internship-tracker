package com.placementtracker.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record StudentUpdateRequest(
        @NotNull @PositiveOrZero BigDecimal cgpa,
        @NotBlank String branch,
        String resumeUrl,
        String skills,
        @NotNull @PositiveOrZero Integer passingYear,
        @NotNull @PositiveOrZero Integer backlogs) {
}
