package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.InterviewRoundResponse;
import com.placementtracker.backend.dto.InterviewRoundUpdateRequest;
import com.placementtracker.backend.entity.InterviewRound;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.repository.ApplicationRepository;
import com.placementtracker.backend.repository.InterviewRoundRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InterviewRoundService {
    private final InterviewRoundRepository interviewRoundRepository;
    private final ApplicationRepository applicationRepository;

    public InterviewRoundService(InterviewRoundRepository interviewRoundRepository,
            ApplicationRepository applicationRepository) {
        this.interviewRoundRepository = interviewRoundRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public List<InterviewRoundResponse> findByApplication(Long applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ResourceNotFoundException("Application not found: " + applicationId);
        }
        return interviewRoundRepository.findByApplicationIdOrderByRoundOrderAsc(applicationId)
                .stream().map(this::toResponse).toList();
    }

    public InterviewRoundResponse update(Long roundId, InterviewRoundUpdateRequest request) {
        InterviewRound round = interviewRoundRepository.findById(roundId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview round not found: " + roundId));
        round.setStatus(request.status());
        round.setScheduledDate(request.scheduledDate());
        round.setRemarks(request.remarks());
        return toResponse(round);
    }

    private InterviewRoundResponse toResponse(InterviewRound round) {
        return new InterviewRoundResponse(round.getId(), round.getRoundName(), round.getRoundOrder(),
                round.getStatus(), round.getScheduledDate(), round.getRemarks());
    }
}
