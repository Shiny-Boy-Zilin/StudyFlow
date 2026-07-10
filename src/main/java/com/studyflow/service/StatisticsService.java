package com.studyflow.service;

import com.studyflow.entity.GpaCourse;
import com.studyflow.entity.StudySession;
import com.studyflow.entity.User;
import com.studyflow.repository.StudySessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private final StudySessionRepository studySessionRepository;
    private final HomeworkService homeworkService;
    private final GpaService gpaService;

    public StatisticsService(StudySessionRepository studySessionRepository,
                             HomeworkService homeworkService,
                             GpaService gpaService) {
        this.studySessionRepository = studySessionRepository;
        this.homeworkService = homeworkService;
        this.gpaService = gpaService;
    }

    @Transactional(readOnly = true)
    public List<StudySession> sessions(User user) {
        return studySessionRepository.findByUserOrderByStudyDateDescCreatedAtDesc(user);
    }

    public int totalStudyMinutes(List<StudySession> sessions) {
        return sessions.stream().mapToInt(StudySession::getMinutes).sum();
    }

    public Map<String, Integer> subjectBreakdown(List<StudySession> sessions) {
        return sessions.stream()
                .collect(Collectors.groupingBy(
                        StudySession::getSubject,
                        LinkedHashMap::new,
                        Collectors.summingInt(StudySession::getMinutes)
                ));
    }

    @Transactional(readOnly = true)
    public Map<String, Integer> weeklyStudyMinutes(User user) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.with(DayOfWeek.MONDAY);
        LocalDate end = start.plusDays(6);
        List<StudySession> weekSessions = studySessionRepository.findByUserAndStudyDateBetween(user, start, end);
        Map<String, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            int minutes = weekSessions.stream()
                    .filter(session -> session.getStudyDate().equals(day))
                    .mapToInt(StudySession::getMinutes)
                    .sum();
            result.put(day.getDayOfWeek().name().substring(0, 3), minutes);
        }
        return result;
    }

    @Transactional(readOnly = true)
    public double homeworkCompletionRate(User user) {
        long total = homeworkService.total(user);
        if (total == 0) {
            return 0;
        }
        return Math.round((homeworkService.completed(user) * 100.0 / total) * 10.0) / 10.0;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> gpaSummary(User user) {
        List<GpaCourse> courses = gpaService.list(user);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("gpa", gpaService.calculateGpa(courses));
        summary.put("courses", courses.size());
        summary.put("credits", courses.stream().mapToDouble(GpaCourse::getCredit).sum());
        return summary;
    }
}
