package com.studyflow.service;

import com.studyflow.dto.ScheduleRequest;
import com.studyflow.entity.ScheduleEvent;
import com.studyflow.entity.User;
import com.studyflow.repository.ScheduleEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScheduleService {

    private final ScheduleEventRepository scheduleEventRepository;

    public ScheduleService(ScheduleEventRepository scheduleEventRepository) {
        this.scheduleEventRepository = scheduleEventRepository;
    }

    @Transactional(readOnly = true)
    public List<ScheduleEvent> list(User user) {
        return scheduleEventRepository.findByUserOrderByEventDateAscStartTimeAsc(user);
    }

    @Transactional(readOnly = true)
    public List<ScheduleEvent> dashboardList(User user) {
        return scheduleEventRepository.findTop5ByUserOrderByEventDateAscStartTimeAsc(user);
    }

    @Transactional
    public ScheduleEvent add(ScheduleRequest request, User user) {
        ScheduleEvent event = new ScheduleEvent();
        applyRequest(event, request);
        event.setUser(user);
        return scheduleEventRepository.save(event);
    }

    @Transactional
    public void update(ScheduleRequest request, User user) {
        ScheduleEvent event = scheduleEventRepository.findByIdAndUser(request.getId(), user)
                .orElseThrow(() -> new IllegalArgumentException("Schedule event not found."));
        applyRequest(event, request);
    }

    @Transactional
    public void delete(Long id, User user) {
        scheduleEventRepository.findByIdAndUser(id, user).ifPresent(scheduleEventRepository::delete);
    }

    private void applyRequest(ScheduleEvent event, ScheduleRequest request) {
        event.setTitle(request.getTitle().trim());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setLocation(request.getLocation());
    }
}
