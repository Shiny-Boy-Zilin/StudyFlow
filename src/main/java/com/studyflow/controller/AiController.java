package com.studyflow.controller;

import com.studyflow.dto.AiRequest;
import com.studyflow.entity.User;
import com.studyflow.service.AiService;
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
public class AiController {

    private final AiService aiService;
    private final UserService userService;

    public AiController(AiService aiService, UserService userService) {
        this.aiService = aiService;
        this.userService = userService;
    }

    @GetMapping("/ai")
    public String ai(Model model, Principal principal) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("aiRequest", new AiRequest());
        model.addAttribute("messages", aiService.history(user));
        return "ai";
    }

    @PostMapping("/ai/ask")
    public String ask(@Valid @ModelAttribute AiRequest aiRequest,
                      BindingResult bindingResult,
                      Principal principal,
                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Ask a question before sending.");
            return "redirect:/ai";
        }
        aiService.ask(aiRequest.getQuestion(), currentUser(principal));
        return "redirect:/ai";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
