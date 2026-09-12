package com.placementtracker.backend.repository;

import com.placementtracker.backend.entity.Application;
import com.placementtracker.backend.entity.ApplicationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByDriveId(Long driveId);
    List<Application> findByDriveIdOrderByAtsScoreSnapshotDesc(Long driveId);
    long countByStatus(ApplicationStatus status);
    long countByDriveIdAndStatus(Long driveId, ApplicationStatus status);

    @Query("select a from Application a join fetch a.student s join fetch s.user join fetch a.drive d join fetch d.company where a.status = :status")
    List<Application> findByStatusWithStudentAndDrive(ApplicationStatus status);
}
