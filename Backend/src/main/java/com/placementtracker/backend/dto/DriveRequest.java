package com.placementtracker.backend.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DriveRequest(
        @NotNull @Positive Long companyId,
        @NotBlank String role,
        @NotNull @Positive BigDecimal packageAmount,
        String eligibilityCriteria,
        @NotNull @PositiveOrZero BigDecimal cgpaCutoff,
        @NotBlank String branch,
        @NotNull @PositiveOrZero Integer backlogLimit,
        @NotNull @Positive Integer passingYear,
        @NotBlank String jobType,
        @NotBlank String location,
        @NotNull @Future LocalDate deadline) {
}
