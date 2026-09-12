package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.ApplicationStatus;
import java.time.LocalDateTime;

public record GlobalApplicationResponse(
        Long applicationId,
        Long studentId,
        String studentName,
        String driveRole,
        String companyName,
        ApplicationStatus status,
        LocalDateTime appliedDate) {
}
