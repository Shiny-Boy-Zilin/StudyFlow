package com.studyflow.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyflow.entity.StudySession;
import com.studyflow.entity.User;
import com.studyflow.service.StatisticsService;
import com.studyflow.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    public StatisticsController(StatisticsService statisticsService, UserService userService, ObjectMapper objectMapper) {
        this.statisticsService = statisticsService;
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/statistics")
    public String statistics(Model model, Principal principal) throws JsonProcessingException {
        User user = currentUser(principal);
        List<StudySession> sessions = statisticsService.sessions(user);
        Map<String, Integer> subjectBreakdown = statisticsService.subjectBreakdown(sessions);
        Map<String, Integer> weeklyStudy = statisticsService.weeklyStudyMinutes(user);
        Map<String, Object> gpaSummary = statisticsService.gpaSummary(user);

        model.addAttribute("user", user);
        model.addAttribute("totalStudyMinutes", statisticsService.totalStudyMinutes(sessions));
        model.addAttribute("homeworkCompletionRate", statisticsService.homeworkCompletionRate(user));
        model.addAttribute("gpaSummary", gpaSummary);
        model.addAttribute("subjectLabelsJson", objectMapper.writeValueAsString(subjectBreakdown.keySet()));
        model.addAttribute("subjectDataJson", objectMapper.writeValueAsString(subjectBreakdown.values()));
        model.addAttribute("weeklyLabelsJson", objectMapper.writeValueAsString(weeklyStudy.keySet()));
        model.addAttribute("weeklyDataJson", objectMapper.writeValueAsString(weeklyStudy.values()));
        return "statistics";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
