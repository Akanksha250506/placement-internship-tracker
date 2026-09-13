package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.ApplicationStatus;
import java.util.Map;

public record StudentDashboardStatsResponse(
    int totalApplications,
    int upcomingDeadlines,
    Map<ApplicationStatus, Long> statusSummary
) {}