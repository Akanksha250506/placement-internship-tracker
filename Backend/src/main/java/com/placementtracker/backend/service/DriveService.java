package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.DriveRequest;
import com.placementtracker.backend.dto.DriveResponse;
import com.placementtracker.backend.entity.Company;
import com.placementtracker.backend.entity.Drive;
import com.placementtracker.backend.entity.Student;
import com.placementtracker.backend.exception.InvalidRequestException;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.repository.CompanyRepository;
import com.placementtracker.backend.repository.DriveRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DriveService {
    private final DriveRepository driveRepository;
    private final CompanyRepository companyRepository;

    public DriveService(DriveRepository driveRepository, CompanyRepository companyRepository) {
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
    }

    public DriveResponse create(DriveRequest request) {
        validateEligibility(request);
        Drive drive = new Drive();
        apply(drive, request);
        return toResponse(driveRepository.save(drive));
    }

    public DriveResponse update(Long id, DriveRequest request) {
        validateEligibility(request);
        Drive drive = getEntity(id);
        apply(drive, request);
        return toResponse(drive);
    }

    @Transactional(readOnly = true)
    public List<DriveResponse> findAll() {
        return driveRepository.findAll().stream().map(this::toResponse).toList();
    }

    public boolean isEligible(Student student, Drive drive) {
        return !student.isBlocked()
                && student.getCgpa() != null
                && student.getCgpa().compareTo(drive.getCgpaCutoff()) >= 0
                && student.getBranch() != null
                && student.getBranch().equalsIgnoreCase(drive.getBranch())
                && (student.getBacklogs() == null || student.getBacklogs() <= drive.getBacklogLimit())
                && student.getPassingYear() != null
                && student.getPassingYear().equals(drive.getPassingYear());
    }

    private void validateEligibility(DriveRequest request) {
        if (request.cgpaCutoff().compareTo(BigDecimal.TEN) > 0) {
            throw new InvalidRequestException("CGPA cutoff cannot exceed 10");
        }
        if (request.deadline().isBefore(LocalDate.now())) {
            throw new InvalidRequestException("Deadline must be today or in the future");
        }
    }

    private void apply(Drive drive, DriveRequest request) {
        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + request.companyId()));
        drive.setCompany(company);
        drive.setRole(request.role());
        drive.setPackageAmount(request.packageAmount());
        drive.setEligibilityCriteria(request.eligibilityCriteria());
        drive.setCgpaCutoff(request.cgpaCutoff());
        drive.setBranch(request.branch());
        drive.setBacklogLimit(request.backlogLimit());
        drive.setPassingYear(request.passingYear());
        drive.setJobType(request.jobType());
        drive.setLocation(request.location());
        drive.setDeadline(request.deadline());
    }

    private Drive getEntity(Long id) {
        return driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found: " + id));
    }

    private DriveResponse toResponse(Drive drive) {
        return new DriveResponse(drive.getId(), drive.getCompany().getId(), drive.getCompany().getName(),
                drive.getRole(), drive.getPackageAmount(), drive.getEligibilityCriteria(), drive.getCgpaCutoff(),
                drive.getBranch(), drive.getBacklogLimit(), drive.getPassingYear(), drive.getJobType(),
                drive.getLocation(), drive.getDeadline());
    }
}
