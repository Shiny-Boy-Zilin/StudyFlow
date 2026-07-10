package com.studyflow.controller;

import com.studyflow.dto.GpaCourseRequest;
import com.studyflow.entity.GpaCourse;
import com.studyflow.entity.User;
import com.studyflow.service.GpaService;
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
import java.util.List;

@Controller
public class GpaController {

    private final GpaService gpaService;
    private final UserService userService;

    public GpaController(GpaService gpaService, UserService userService) {
        this.gpaService = gpaService;
        this.userService = userService;
    }

    @GetMapping("/gpa")
    public String gpa(Model model, Principal principal) {
        User user = currentUser(principal);
        List<GpaCourse> courses = gpaService.list(user);
        model.addAttribute("user", user);
        model.addAttribute("courses", courses);
        model.addAttribute("gpa", gpaService.calculateGpa(courses));
        model.addAttribute("gpaCourseRequest", new GpaCourseRequest());
        return "gpa";
    }

    @PostMapping("/gpa/add")
    public String add(@Valid @ModelAttribute GpaCourseRequest gpaCourseRequest,
                      BindingResult bindingResult,
                      Principal principal,
                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Course name, grade, and positive credits are required.");
            return "redirect:/gpa";
        }
        gpaService.add(gpaCourseRequest, currentUser(principal));
        return "redirect:/gpa";
    }

    @PostMapping("/gpa/delete")
    public String delete(@RequestParam Long id, Principal principal) {
        gpaService.delete(id, currentUser(principal));
        return "redirect:/gpa";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
