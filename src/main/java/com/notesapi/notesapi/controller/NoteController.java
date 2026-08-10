package com.notesapi.notesapi.controller;

import com.notesapi.notesapi.model.Note;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/notes")
public class NoteController {

    // Stage 2: In-memory structured storage of Note objects inside the controller
    private final List<Note> notes = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @GetMapping
    public ResponseEntity<List<Note>> getNotes(
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // Filter by favorite in the controller
        List<Note> filtered = notes.stream()
                .filter(note -> favorite == null || Objects.equals(note.getFavorite(), favorite))
                .collect(Collectors.toList());

        // Paginate in the controller
        int start = page * size;
        if (start >= filtered.size()) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        int end = Math.min(start + size, filtered.size());
        List<Note> paginated = filtered.subList(start, end);

        return ResponseEntity.ok(paginated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getNoteById(@PathVariable Long id) {
        Note foundNote = notes.stream()
                .filter(note -> Objects.equals(note.getId(), id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        return ResponseEntity.ok(foundNote);
    }

    @PostMapping
    public ResponseEntity<Note> createNote(@RequestBody Note requestNote) {
        // Validation of request fields in the controller
        if (requestNote.getTitle() == null || requestNote.getTitle().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (requestNote.getContent() == null || requestNote.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content is required");
        }

        requestNote.setId(idSequence.getAndIncrement());
        requestNote.setFavorite(requestNote.getFavorite() != null ? requestNote.getFavorite() : false);
        requestNote.setCreatedAt(LocalDateTime.now());
        requestNote.setUpdatedAt(LocalDateTime.now());

        notes.add(requestNote);
        return ResponseEntity.status(HttpStatus.CREATED).body(requestNote);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@PathVariable Long id, @RequestBody Note requestNote) {
        Note foundNote = notes.stream()
                .filter(note -> Objects.equals(note.getId(), id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        if (requestNote.getTitle() == null || requestNote.getTitle().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (requestNote.getContent() == null || requestNote.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content is required");
        }

        foundNote.setTitle(requestNote.getTitle());
        foundNote.setContent(requestNote.getContent());
        if (requestNote.getFavorite() != null) {
            foundNote.setFavorite(requestNote.getFavorite());
        }
        foundNote.setUpdatedAt(LocalDateTime.now());

        return ResponseEntity.ok(foundNote);
    }

    @PatchMapping("/{id}/favorite")
    public ResponseEntity<Note> toggleFavorite(@PathVariable Long id, @RequestBody Note requestNote) {
        Note foundNote = notes.stream()
                .filter(note -> Objects.equals(note.getId(), id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        if (requestNote.getFavorite() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Favorite status is required");
        }

        foundNote.setFavorite(requestNote.getFavorite());
        foundNote.setUpdatedAt(LocalDateTime.now());

        return ResponseEntity.ok(foundNote);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        boolean removed = notes.removeIf(note -> Objects.equals(note.getId(), id));
        if (!removed) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
        }
        return ResponseEntity.noContent().build();
    }
}
