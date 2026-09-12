package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.ApplicationStatus;
import java.time.LocalDateTime;

public record ApplicationStatusHistoryResponse(
        Long id,
        ApplicationStatus status,
        LocalDateTime changedAt,
        String remarks) {
}
