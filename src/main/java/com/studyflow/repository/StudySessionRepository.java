package com.studyflow.repository;

import com.studyflow.entity.StudySession;
import com.studyflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    List<StudySession> findByUserOrderByStudyDateDescCreatedAtDesc(User user);
    List<StudySession> findTop6ByUserOrderByStudyDateDescCreatedAtDesc(User user);
    List<StudySession> findByUserAndStudyDateBetween(User user, LocalDate start, LocalDate end);
}
