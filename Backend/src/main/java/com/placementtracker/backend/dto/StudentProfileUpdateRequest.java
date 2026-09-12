package com.placementtracker.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record StudentProfileUpdateRequest(@NotNull @DecimalMin("0.0") @DecimalMax("10.0") BigDecimal cgpa,
    @NotBlank String branch, @NotNull @Positive Integer passingYear, String skills, String phone) {}
