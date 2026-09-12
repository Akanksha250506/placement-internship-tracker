package com.placementtracker.backend.dto;

import com.placementtracker.backend.entity.InterviewRoundStatus;
import java.time.LocalDate;

public record InterviewRoundResponse(
        Long id,
        String roundName,
        Integer roundOrder,
        InterviewRoundStatus status,
        LocalDate scheduledDate,
        String remarks) {
}
