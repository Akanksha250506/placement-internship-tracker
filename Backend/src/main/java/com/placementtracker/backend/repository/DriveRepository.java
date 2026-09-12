package com.placementtracker.backend.repository;

import com.placementtracker.backend.entity.Drive;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriveRepository extends JpaRepository<Drive, Long> {
    List<Drive> findByCompanyId(Long companyId);
}
