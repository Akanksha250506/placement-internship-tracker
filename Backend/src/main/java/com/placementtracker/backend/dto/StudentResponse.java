package com.placementtracker.backend.dto;

import java.math.BigDecimal;

public record StudentResponse(
        Long id,
        Long userId,
        String name,
        String email,
        BigDecimal cgpa,
        String branch,
        String resumeUrl,
        String skills,
        String phone,
        boolean blocked,
        Integer passingYear,
        Integer backlogs) {
}
