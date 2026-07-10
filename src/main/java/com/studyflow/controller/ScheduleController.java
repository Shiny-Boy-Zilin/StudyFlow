package com.studyflow.controller;

import com.studyflow.dto.ScheduleRequest;
import com.studyflow.entity.User;
import com.studyflow.service.ScheduleService;
import com.studyflow.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final UserService userService;

    public ScheduleController(ScheduleService scheduleService, UserService userService) {
        this.scheduleService = scheduleService;
        this.userService = userService;
    }

    @GetMapping("/schedule")
    public String schedule(Model model, Principal principal) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("events", scheduleService.list(user));
        model.addAttribute("scheduleRequest", new ScheduleRequest());
        return "schedule";
    }

    @PostMapping("/schedule/add")
    public String add(@Valid @ModelAttribute ScheduleRequest scheduleRequest,
                      BindingResult bindingResult,
                      Principal principal,
                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Title, date, and start time are required.");
            return "redirect:/schedule";
        }
        scheduleService.add(scheduleRequest, currentUser(principal));
        return "redirect:/schedule";
    }

    @PostMapping("/schedule/update")
    public String update(@Valid @ModelAttribute ScheduleRequest scheduleRequest,
                         BindingResult bindingResult,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Unable to update schedule event.");
            return "redirect:/schedule";
        }
        scheduleService.update(scheduleRequest, currentUser(principal));
        return "redirect:/schedule";
    }

    @PostMapping("/schedule/delete")
    public String delete(@RequestParam Long id, Principal principal) {
        scheduleService.delete(id, currentUser(principal));
        return "redirect:/schedule";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
