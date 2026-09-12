package com.placementtracker.backend.dto;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardStatsResponse(
        long totalStudents,
        long totalPlaced,
        BigDecimal placementPercentage,
        Map<String, Long> branchWisePlacements,
        Map<String, Long> companyWisePlacements,
        BigDecimal averagePackage,
        BigDecimal highestPackage) {
}
