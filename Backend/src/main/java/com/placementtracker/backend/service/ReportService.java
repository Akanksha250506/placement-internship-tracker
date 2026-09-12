package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.DashboardStatsResponse;
import com.placementtracker.backend.entity.ApplicationStatus;
import com.placementtracker.backend.repository.ApplicationRepository;
import com.placementtracker.backend.repository.StudentRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {
    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;

    public ReportService(ApplicationRepository applicationRepository, StudentRepository studentRepository) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse dashboardStats() {
        var placed = applicationRepository.findByStatusWithStudentAndDrive(ApplicationStatus.SELECTED);
        long totalStudents = studentRepository.count();
        BigDecimal placementPercentage = totalStudents == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(placed.size() * 100.0 / totalStudents).setScale(2, RoundingMode.HALF_UP);

        Map<String, Long> branchStats = placed.stream()
                .collect(Collectors.groupingBy(application -> application.getStudent().getBranch(),
                        LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> companyStats = placed.stream()
                .collect(Collectors.groupingBy(application -> application.getDrive().getCompany().getName(),
                        LinkedHashMap::new, Collectors.counting()));

        var packages = placed.stream()
                .map(application -> application.getDrive().getPackageAmount())
                .filter(java.util.Objects::nonNull)
                .toList();
        BigDecimal average = packages.isEmpty() ? BigDecimal.ZERO
                : packages.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(packages.size()), 2, RoundingMode.HALF_UP);
        BigDecimal highest = packages.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);

        return new DashboardStatsResponse(totalStudents, placed.size(), placementPercentage, branchStats, companyStats,
                average, highest);
    }
}
