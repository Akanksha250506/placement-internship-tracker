package com.placementtracker.backend.controller;

import com.placementtracker.backend.dto.InterviewRoundResponse;
import com.placementtracker.backend.dto.InterviewRoundUpdateRequest;
import com.placementtracker.backend.service.InterviewRoundService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class InterviewRoundController {
    private final InterviewRoundService interviewRoundService;

    public InterviewRoundController(InterviewRoundService interviewRoundService) {
        this.interviewRoundService = interviewRoundService;
    }

    @GetMapping("/applications/{applicationId}/rounds")
    public List<InterviewRoundResponse> findByApplication(@PathVariable Long applicationId) {
        return interviewRoundService.findByApplication(applicationId);
    }

    @PutMapping("/rounds/{roundId}")
    public InterviewRoundResponse update(@PathVariable Long roundId,
            @Valid @RequestBody InterviewRoundUpdateRequest request) {
        return interviewRoundService.update(roundId, request);
    }
}
