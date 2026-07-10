package com.studyflow.repository;

import com.studyflow.entity.Homework;
import com.studyflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HomeworkRepository extends JpaRepository<Homework, Long> {
    List<Homework> findByUserOrderByCompletedAscDueDateAsc(User user);
    List<Homework> findTop5ByUserOrderByCompletedAscDueDateAsc(User user);
    Optional<Homework> findByIdAndUser(Long id, User user);
    long countByUser(User user);
    long countByUserAndCompleted(User user, boolean completed);
    long countByUserAndCompletedFalseAndDueDateBefore(User user, LocalDate dueDate);
}
