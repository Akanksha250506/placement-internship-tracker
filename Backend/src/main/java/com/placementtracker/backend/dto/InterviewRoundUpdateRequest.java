package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.InterviewRoundStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record InterviewRoundUpdateRequest(
        @NotNull InterviewRoundStatus status,
        LocalDate scheduledDate,
        String remarks) {
}
