package com.studyflow.service;

import com.studyflow.dto.StudySessionRequest;
import com.studyflow.entity.StudySession;
import com.studyflow.entity.User;
import com.studyflow.repository.StudySessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudySessionService {

    private final StudySessionRepository studySessionRepository;

    public StudySessionService(StudySessionRepository studySessionRepository) {
        this.studySessionRepository = studySessionRepository;
    }

    @Transactional(readOnly = true)
    public List<StudySession> list(User user) {
        return studySessionRepository.findByUserOrderByStudyDateDescCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<StudySession> recent(User user) {
        return studySessionRepository.findTop6ByUserOrderByStudyDateDescCreatedAtDesc(user);
    }

    @Transactional
    public StudySession save(StudySessionRequest request, User user) {
        StudySession session = new StudySession();
        session.setSubject(request.getSubject().trim());
        session.setMinutes(request.getMinutes());
        session.setStudyDate(request.getStudyDate() == null ? LocalDate.now() : request.getStudyDate());
        session.setUser(user);
        return studySessionRepository.save(session);
    }
}
