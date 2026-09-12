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
import com.placementtracker.backend.dto.ApplicationStatusHistoryResponse;
import com.placementtracker.backend.dto.GlobalApplicationResponse;
import com.placementtracker.backend.entity.ApplicationStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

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

    @GetMapping
    public List<GlobalApplicationResponse> findAll(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) Long driveId,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate) {
        return applicationService.findAll(status, driveId, fromDate, toDate);
    }

    @GetMapping("/{id}/history")
    public List<ApplicationStatusHistoryResponse> history(@PathVariable Long id) {
        return applicationService.history(id);
    }

    @PostMapping(value = "/{id}/offer-letter", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void uploadOfferLetter(@PathVariable Long id, @RequestPart("file") MultipartFile file) {
        applicationService.uploadOfferLetter(id, file);
    }
}
