package com.studyflow.repository;

import com.studyflow.entity.ScheduleEvent;
import com.studyflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScheduleEventRepository extends JpaRepository<ScheduleEvent, Long> {
    List<ScheduleEvent> findByUserOrderByEventDateAscStartTimeAsc(User user);
    List<ScheduleEvent> findTop5ByUserOrderByEventDateAscStartTimeAsc(User user);
    Optional<ScheduleEvent> findByIdAndUser(Long id, User user);
}
