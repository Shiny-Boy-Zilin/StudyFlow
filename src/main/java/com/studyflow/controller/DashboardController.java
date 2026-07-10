package com.studyflow.controller;

import com.studyflow.entity.User;
import com.studyflow.service.GpaService;
import com.studyflow.service.HomeworkService;
import com.studyflow.service.NoteService;
import com.studyflow.service.ScheduleService;
import com.studyflow.service.StudySessionService;
import com.studyflow.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class DashboardController {

    private final UserService userService;
    private final HomeworkService homeworkService;
    private final ScheduleService scheduleService;
    private final NoteService noteService;
    private final StudySessionService studySessionService;
    private final GpaService gpaService;

    public DashboardController(UserService userService,
                               HomeworkService homeworkService,
                               ScheduleService scheduleService,
                               NoteService noteService,
                               StudySessionService studySessionService,
                               GpaService gpaService) {
        this.userService = userService;
        this.homeworkService = homeworkService;
        this.scheduleService = scheduleService;
        this.noteService = noteService;
        this.studySessionService = studySessionService;
        this.gpaService = gpaService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("homeworkItems", homeworkService.dashboardList(user));
        model.addAttribute("scheduleEvents", scheduleService.dashboardList(user));
        model.addAttribute("notes", noteService.dashboardList(user));
        model.addAttribute("recentSessions", studySessionService.recent(user));
        model.addAttribute("homeworkTotal", homeworkService.total(user));
        model.addAttribute("homeworkCompleted", homeworkService.completed(user));
        model.addAttribute("homeworkOverdue", homeworkService.overdue(user));
        model.addAttribute("gpa", gpaService.calculateGpa(user));
        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        model.addAttribute("user", currentUser(principal));
        return "profile";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
