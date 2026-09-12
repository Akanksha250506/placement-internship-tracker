package com.placementtracker.backend.repository;

import com.placementtracker.backend.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByBranchIgnoreCase(String branch);
    List<Student> findByBlocked(boolean blocked);
    long countByBlockedFalse();

    @Query("select count(s) from Student s where s.blocked = false")
    long countActiveStudents();
    @Query("select s from Student s join fetch s.user where s.user.email = :email")
    Optional<Student> findByUserEmail(String email);
}
