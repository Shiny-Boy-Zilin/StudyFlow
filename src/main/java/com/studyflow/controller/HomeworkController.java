package com.studyflow.controller;

import com.studyflow.dto.HomeworkRequest;
import com.studyflow.entity.Homework;
import com.studyflow.entity.User;
import com.studyflow.service.HomeworkService;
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
public class HomeworkController {

    private final HomeworkService homeworkService;
    private final UserService userService;

    public HomeworkController(HomeworkService homeworkService, UserService userService) {
        this.homeworkService = homeworkService;
        this.userService = userService;
    }

    @GetMapping("/homework")
    public String homework(Model model, Principal principal) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("homeworkItems", homeworkService.list(user));
        model.addAttribute("homeworkRequest", new HomeworkRequest());
        model.addAttribute("priorities", Homework.Priority.values());
        return "homework";
    }

    @PostMapping("/homework/add")
    public String add(@Valid @ModelAttribute HomeworkRequest homeworkRequest,
                      BindingResult bindingResult,
                      Principal principal,
                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Title and subject are required.");
            return "redirect:/homework";
        }
        homeworkService.add(homeworkRequest, currentUser(principal));
        return "redirect:/homework";
    }

    @PostMapping("/homework/update")
    public String update(@Valid @ModelAttribute HomeworkRequest homeworkRequest,
                         BindingResult bindingResult,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Unable to update homework item.");
            return "redirect:/homework";
        }
        homeworkService.update(homeworkRequest, currentUser(principal));
        return "redirect:/homework";
    }

    @PostMapping("/homework/delete")
    public String delete(@RequestParam Long id, Principal principal) {
        homeworkService.delete(id, currentUser(principal));
        return "redirect:/homework";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
