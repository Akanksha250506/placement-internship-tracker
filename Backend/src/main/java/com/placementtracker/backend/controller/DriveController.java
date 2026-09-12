package com.placementtracker.backend.controller;

import com.placementtracker.backend.dto.ApplicantResponse;
import com.placementtracker.backend.dto.DriveRequest;
import com.placementtracker.backend.dto.DriveResponse;
import com.placementtracker.backend.service.ApplicationService;
import com.placementtracker.backend.service.DriveService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/drives")
public class DriveController {
    private final DriveService driveService;
    private final ApplicationService applicationService;

    public DriveController(DriveService driveService, ApplicationService applicationService) {
        this.driveService = driveService;
        this.applicationService = applicationService;
    }

    // TODO: secure with ADMIN role check
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DriveResponse create(@Valid @RequestBody DriveRequest request) {
        return driveService.create(request);
    }

    // TODO: secure with ADMIN role check; deadline changes use this endpoint
    @PutMapping("/{id}")
    public DriveResponse update(@PathVariable Long id, @Valid @RequestBody DriveRequest request) {
        return driveService.update(id, request);
    }

    // TODO: secure with ADMIN role check
    @GetMapping
    public List<DriveResponse> findAll() {
        return driveService.findAll();
    }

    // TODO: secure with ADMIN role check
    @GetMapping("/{driveId}/applicants")
    public List<ApplicantResponse> applicants(@PathVariable Long driveId,
            @RequestParam(required = false) Integer minAtsScore,
            @RequestParam(defaultValue = "ats_desc") String sort) {
        return applicationService.applicants(driveId, minAtsScore, sort);
    }
}
