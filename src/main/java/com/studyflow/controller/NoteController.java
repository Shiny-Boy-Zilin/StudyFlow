package com.studyflow.controller;

import com.studyflow.dto.NoteRequest;
import com.studyflow.entity.User;
import com.studyflow.service.NoteService;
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
public class NoteController {

    private final NoteService noteService;
    private final UserService userService;

    public NoteController(NoteService noteService, UserService userService) {
        this.noteService = noteService;
        this.userService = userService;
    }

    @GetMapping("/notes")
    public String notes(Model model, Principal principal) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("notes", noteService.list(user));
        model.addAttribute("noteRequest", new NoteRequest());
        return "notes";
    }

    @PostMapping("/notes/add")
    public String add(@Valid @ModelAttribute NoteRequest noteRequest,
                      BindingResult bindingResult,
                      Principal principal,
                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Title and note content are required.");
            return "redirect:/notes";
        }
        noteService.add(noteRequest, currentUser(principal));
        return "redirect:/notes";
    }

    @PostMapping("/notes/update")
    public String update(@Valid @ModelAttribute NoteRequest noteRequest,
                         BindingResult bindingResult,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Unable to update note.");
            return "redirect:/notes";
        }
        noteService.update(noteRequest, currentUser(principal));
        return "redirect:/notes";
    }

    @PostMapping("/notes/delete")
    public String delete(@RequestParam Long id, Principal principal) {
        noteService.delete(id, currentUser(principal));
        return "redirect:/notes";
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }
}
