package com.placementtracker.backend.controller;

import com.placementtracker.backend.dto.ApplicantResponse;
import com.placementtracker.backend.dto.ApplicationStatusRequest;
import com.placementtracker.backend.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // TODO: secure with ADMIN role check
    @PutMapping("/{id}/status")
    public ApplicantResponse updateStatus(@PathVariable Long id,
            @Valid @RequestBody ApplicationStatusRequest request) {
        return applicationService.updateStatus(id, request);
    }
}
