package com.placementtracker.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "applications")
@Getter
@Setter
@NoArgsConstructor
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drive_id", nullable = false)
    private Drive drive;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    private LocalDateTime appliedDate;
    private Integer atsScoreSnapshot;
    private String offerLetterUrl;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InterviewRound> interviewRounds = new ArrayList<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApplicationStatusHistory> statusHistory = new ArrayList<>();

    @PrePersist
    private void createDefaultInterviewRounds() {
        if (interviewRounds.isEmpty()) {
            addRound("Online Test", 1);
            addRound("Technical", 2);
            addRound("HR", 3);
        }
        if (statusHistory.isEmpty()) {
            addInitialStatusHistory();
        }
    }

    private void addRound(String name, int order) {
        InterviewRound round = new InterviewRound();
        round.setApplication(this);
        round.setRoundName(name);
        round.setRoundOrder(order);
        round.setStatus(InterviewRoundStatus.PENDING);
        interviewRounds.add(round);
    }

    private void addInitialStatusHistory() {
        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setApplication(this);
        history.setStatus(ApplicationStatus.APPLIED);
        statusHistory.add(history);
    }
}
