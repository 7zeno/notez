package com.notez.notez.controller;

import com.notez.notez.model.Note;
import com.notez.notez.model.User;
import com.notez.notez.repository.NoteRepository;
import com.notez.notez.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    @Autowired private NoteRepository noteRepository;
    @Autowired private UserRepository userRepository;

    private User getSessionUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return null;
        return userRepository.findById(userId).orElse(null);
    }

    @GetMapping
    public ResponseEntity<?> getNotes(HttpSession session) {
        User user = getSessionUser(session);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        return ResponseEntity.ok(noteRepository.findByUser(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getNote(@PathVariable Long id, HttpSession session) {
        User user = getSessionUser(session);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        Optional<Note> note = noteRepository.findById(id);
        if (note.isEmpty() || !note.get().getUser().getUserId().equals(user.getUserId()))
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        return ResponseEntity.ok(note.get());
    }

    @PostMapping
    public ResponseEntity<?> createNote(@RequestBody Map<String, String> body, HttpSession session) {
        User user = getSessionUser(session);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        Note note = new Note();
        note.setUser(user);
        note.setTitle(body.get("title"));
        note.setContent(body.get("content"));
        return ResponseEntity.ok(noteRepository.save(note));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        User user = getSessionUser(session);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        Optional<Note> existing = noteRepository.findById(id);
        if (existing.isEmpty() || !existing.get().getUser().getUserId().equals(user.getUserId()))
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        Note note = existing.get();
        note.setTitle(body.get("title"));
        note.setContent(body.get("content"));
        note.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(noteRepository.save(note));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id, HttpSession session) {
        User user = getSessionUser(session);
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        Optional<Note> existing = noteRepository.findById(id);
        if (existing.isEmpty() || !existing.get().getUser().getUserId().equals(user.getUserId()))
            return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        noteRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Note deleted"));
    }
}