package com.studyflow.controller;

import com.studyflow.dto.StudySessionRequest;
import com.studyflow.entity.User;
import com.studyflow.service.StudySessionService;
import com.studyflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class TimerController {

    private final StudySessionService studySessionService;
    private final UserService userService;

    public TimerController(StudySessionService studySessionService, UserService userService) {
        this.studySessionService = studySessionService;
        this.userService = userService;
    }

    @GetMapping("/timer")
    public String timer(Model model, Principal principal) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("studySessionRequest", new StudySessionRequest());
        model.addAttribute("sessions", studySessionService.recent(user));
        return "timer";
    }

    @PostMapping("/timer/save")
    public String save(@Valid @ModelAttribute StudySessionRequest studySessionRequest,
                       BindingResult bindingResult,
                       Principal principal,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Subject and minutes are required.");
            return "redirect:/timer";
        }
        studySessionService.save(studySessionRequest, currentUser(principal));
        redirectAttributes.addFlashAttribute("success", "Study session saved.");
        return "redirect:/timer";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
