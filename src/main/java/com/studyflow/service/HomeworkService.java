package com.studyflow.service;

import com.studyflow.dto.HomeworkRequest;
import com.studyflow.entity.Homework;
import com.studyflow.entity.User;
import com.studyflow.repository.HomeworkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class HomeworkService {

    private final HomeworkRepository homeworkRepository;

    public HomeworkService(HomeworkRepository homeworkRepository) {
        this.homeworkRepository = homeworkRepository;
    }

    @Transactional(readOnly = true)
    public List<Homework> list(User user) {
        return homeworkRepository.findByUserOrderByCompletedAscDueDateAsc(user);
    }

    @Transactional(readOnly = true)
    public List<Homework> dashboardList(User user) {
        return homeworkRepository.findTop5ByUserOrderByCompletedAscDueDateAsc(user);
    }

    @Transactional
    public Homework add(HomeworkRequest request, User user) {
        Homework homework = new Homework();
        applyRequest(homework, request);
        homework.setUser(user);
        return homeworkRepository.save(homework);
    }

    @Transactional
    public void update(HomeworkRequest request, User user) {
        Homework homework = homeworkRepository.findByIdAndUser(request.getId(), user)
                .orElseThrow(() -> new IllegalArgumentException("Homework item not found."));
        applyRequest(homework, request);
    }

    @Transactional
    public void setCompleted(Long id, boolean completed, User user) {
        Homework homework = homeworkRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Homework item not found."));
        homework.setCompleted(completed);
    }

    @Transactional
    public void delete(Long id, User user) {
        homeworkRepository.findByIdAndUser(id, user).ifPresent(homeworkRepository::delete);
    }

    @Transactional(readOnly = true)
    public long total(User user) {
        return homeworkRepository.countByUser(user);
    }

    @Transactional(readOnly = true)
    public long completed(User user) {
        return homeworkRepository.countByUserAndCompleted(user, true);
    }

    @Transactional(readOnly = true)
    public long overdue(User user) {
        return homeworkRepository.countByUserAndCompletedFalseAndDueDateBefore(user, LocalDate.now());
    }

    private void applyRequest(Homework homework, HomeworkRequest request) {
        homework.setTitle(request.getTitle().trim());
        homework.setSubject(request.getSubject().trim());
        homework.setDescription(request.getDescription());
        homework.setDueDate(request.getDueDate());
        homework.setPriority(request.getPriority() == null ? Homework.Priority.MEDIUM : request.getPriority());
        homework.setCompleted(request.isCompleted());
    }
}
