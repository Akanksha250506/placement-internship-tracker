package com.placementtracker.backend.repository;

import com.placementtracker.backend.entity.InterviewRound;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {
    List<InterviewRound> findByApplicationIdOrderByRoundOrderAsc(Long applicationId);
}