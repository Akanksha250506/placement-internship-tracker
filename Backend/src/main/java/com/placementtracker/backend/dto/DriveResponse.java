package com.placementtracker.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DriveResponse(
        Long id,
        Long companyId,
        String companyName,
        String role,
        BigDecimal packageAmount,
        String eligibilityCriteria,
        BigDecimal cgpaCutoff,
        String branch,
        Integer backlogLimit,
        Integer passingYear,
        String jobType,
        String location,
        LocalDate deadline) {
}
