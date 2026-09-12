package com.placementtracker.backend.dto;
import com.placementtracker.backend.entity.ApplicationStatus;
import java.time.LocalDateTime;
public record StudentApplicationResponse(Long id, ApplicationStatus status, String role, String companyName,
    LocalDateTime appliedDate, boolean offerLetterAvailable) {}
