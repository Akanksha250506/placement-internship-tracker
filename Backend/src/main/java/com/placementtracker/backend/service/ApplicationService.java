package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.ApplicantResponse;
import com.placementtracker.backend.dto.ApplicationStatusRequest;
import com.placementtracker.backend.dto.ApplicationStatusHistoryResponse;
import com.placementtracker.backend.dto.GlobalApplicationResponse;
import com.placementtracker.backend.entity.Application;
import com.placementtracker.backend.entity.ApplicationStatus;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.repository.ApplicationRepository;
import com.placementtracker.backend.repository.DriveRepository;
import com.placementtracker.backend.repository.ApplicationStatusHistoryRepository;
import com.placementtracker.backend.repository.NotificationRepository;
import com.placementtracker.backend.service.FileStorageService;
import com.placementtracker.backend.entity.Notification;
import com.placementtracker.backend.exception.InvalidRequestException;
import org.springframework.web.multipart.MultipartFile;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final DriveRepository driveRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final NotificationRepository notificationRepository;
    private final FileStorageService fileStorageService;

    public ApplicationService(ApplicationRepository applicationRepository, DriveRepository driveRepository,
            ApplicationStatusHistoryRepository historyRepository, NotificationRepository notificationRepository,
            FileStorageService fileStorageService) {
        this.applicationRepository = applicationRepository;
        this.driveRepository = driveRepository;
        this.historyRepository = historyRepository;
        this.notificationRepository = notificationRepository;
        this.fileStorageService = fileStorageService;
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
        var history = new com.placementtracker.backend.entity.ApplicationStatusHistory();
        history.setApplication(application);
        history.setStatus(request.status());
        history.setRemarks(request.remarks());
        historyRepository.save(history);
        Notification notification = new Notification();
        notification.setStudent(application.getStudent());
        notification.setMessage("Your application for " + application.getDrive().getRole() + " at "
                + application.getDrive().getCompany().getName() + " is now " + request.status());
        notificationRepository.save(notification);
        return toResponse(application);
    }

    public void uploadOfferLetter(Long id, MultipartFile file) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        if (application.getStatus() != ApplicationStatus.SELECTED) {
            throw new InvalidRequestException("Offer letters can only be uploaded for SELECTED applications");
        }
        application.setOfferLetterUrl(fileStorageService.store(file, "offer-letters"));
    }

    @Transactional(readOnly = true)
    public List<ApplicationStatusHistoryResponse> history(Long id) {
        if (!applicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Application not found: " + id);
        }
        return historyRepository.findByApplicationIdOrderByChangedAtAsc(id).stream()
                .map(item -> new ApplicationStatusHistoryResponse(item.getId(), item.getStatus(),
                        item.getChangedAt(), item.getRemarks()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GlobalApplicationResponse> findAll(ApplicationStatus status, Long driveId,
            LocalDate fromDate, LocalDate toDate) {
        LocalDateTime from = fromDate == null ? null : fromDate.atStartOfDay();
        LocalDateTime to = toDate == null ? null : toDate.plusDays(1).atStartOfDay();
        return applicationRepository.findAllForAdmin(status, driveId, from, to).stream()
                .map(application -> new GlobalApplicationResponse(application.getId(),
                        application.getStudent().getId(), application.getStudent().getUser().getName(),
                        application.getDrive().getRole(), application.getDrive().getCompany().getName(),
                        application.getStatus(), application.getAppliedDate()))
                .toList();
    }

    private ApplicantResponse toResponse(Application application) {
        var student = application.getStudent();
        var user = student.getUser();
        return new ApplicantResponse(application.getId(), student.getId(), user.getName(), user.getEmail(),
                student.getBranch(), student.getCgpa(), application.getAtsScoreSnapshot(), application.getStatus(),
                application.getAppliedDate());
    }
}
