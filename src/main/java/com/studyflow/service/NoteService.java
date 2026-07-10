package com.studyflow.service;

import com.studyflow.dto.NoteRequest;
import com.studyflow.entity.Note;
import com.studyflow.entity.User;
import com.studyflow.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Transactional(readOnly = true)
    public List<Note> list(User user) {
        return noteRepository.findByUserOrderByUpdatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Note> dashboardList(User user) {
        return noteRepository.findTop4ByUserOrderByUpdatedAtDesc(user);
    }

    @Transactional
    public Note add(NoteRequest request, User user) {
        Note note = new Note();
        applyRequest(note, request);
        note.setUser(user);
        return noteRepository.save(note);
    }

    @Transactional
    public void update(NoteRequest request, User user) {
        Note note = noteRepository.findByIdAndUser(request.getId(), user)
                .orElseThrow(() -> new IllegalArgumentException("Note not found."));
        applyRequest(note, request);
    }

    @Transactional
    public void delete(Long id, User user) {
        noteRepository.findByIdAndUser(id, user).ifPresent(noteRepository::delete);
    }

    private void applyRequest(Note note, NoteRequest request) {
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent().trim());
        note.setSubject(request.getSubject());
    }
}
