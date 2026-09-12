package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.ApplicationStatus;
import java.time.LocalDateTime;

public record ApplicantResponse(
        Long applicationId,
        Long studentId,
        String studentName,
        String email,
        String branch,
        java.math.BigDecimal cgpa,
        Integer atsScore,
        ApplicationStatus status,
        LocalDateTime appliedDate) {
}
