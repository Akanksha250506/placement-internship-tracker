package com.placementtracker.backend.repository;

import com.placementtracker.backend.entity.Application;
import com.placementtracker.backend.entity.ApplicationStatus;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByDriveId(Long driveId);
    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);
    @Query("select a from Application a join fetch a.drive d join fetch d.company where a.student.id = :studentId order by a.appliedDate desc")
    List<Application> findByStudentIdWithDrive(Long studentId);
    List<Application> findByDriveIdOrderByAtsScoreSnapshotDesc(Long driveId);
        @Query("select a from Application a join fetch a.student s join fetch s.user join fetch a.drive d join fetch d.company "
            + "where (:status is null or a.status = :status) and (:driveId is null or d.id = :driveId) "
            + "and (:fromDate is null or a.appliedDate >= :fromDate) and (:toDate is null or a.appliedDate < :toDate)")
        List<Application> findAllForAdmin(ApplicationStatus status, Long driveId, LocalDateTime fromDate, LocalDateTime toDate);
    long countByStatus(ApplicationStatus status);
    long countByDriveIdAndStatus(Long driveId, ApplicationStatus status);

    @Query("select a from Application a join fetch a.student s join fetch s.user join fetch a.drive d join fetch d.company where a.status = :status")
    List<Application> findByStatusWithStudentAndDrive(ApplicationStatus status);
}
