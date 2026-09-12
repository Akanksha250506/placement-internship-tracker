package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusRequest(@NotNull ApplicationStatus status, String remarks) {
}
