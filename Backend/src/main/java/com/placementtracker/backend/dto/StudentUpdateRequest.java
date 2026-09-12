package com.placementtracker.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import java.math.BigDecimal;

public record StudentUpdateRequest(
        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal cgpa,
        @NotBlank String branch,
        String resumeUrl,
        String skills,
        @NotNull @PositiveOrZero Integer passingYear,
        @NotNull @PositiveOrZero Integer backlogs) {
}
