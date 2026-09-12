package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.ApplicantResponse;
import com.placementtracker.backend.dto.ApplicationStatusRequest;
import com.placementtracker.backend.entity.Application;
import com.placementtracker.backend.entity.ApplicationStatus;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.repository.ApplicationRepository;
import com.placementtracker.backend.repository.DriveRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final DriveRepository driveRepository;

    public ApplicationService(ApplicationRepository applicationRepository, DriveRepository driveRepository) {
        this.applicationRepository = applicationRepository;
        this.driveRepository = driveRepository;
    }

    @Transactional(readOnly = true)
    public List<ApplicantResponse> applicants(Long driveId, Integer minAtsScore, String sort) {
        if (!driveRepository.existsById(driveId)) {
            throw new ResourceNotFoundException("Drive not found: " + driveId);
        }
        List<Application> applications = applicationRepository.findByDriveId(driveId);
        if (minAtsScore != null) {
            applications = applications.stream()
                    .filter(application -> application.getAtsScoreSnapshot() != null
                            && application.getAtsScoreSnapshot() >= minAtsScore)
                    .toList();
        }
        if ("ats_desc".equalsIgnoreCase(sort)) {
            applications = applications.stream()
                    .sorted(Comparator.comparing(Application::getAtsScoreSnapshot,
                            Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
        }
        return applications.stream().map(this::toResponse).toList();
    }

    public ApplicantResponse updateStatus(Long id, ApplicationStatusRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        application.setStatus(request.status());
        return toResponse(application);
    }

    private ApplicantResponse toResponse(Application application) {
        var student = application.getStudent();
        var user = student.getUser();
        return new ApplicantResponse(application.getId(), student.getId(), user.getName(), user.getEmail(),
                student.getBranch(), student.getCgpa(), application.getAtsScoreSnapshot(), application.getStatus(),
                application.getAppliedDate());
    }
}
