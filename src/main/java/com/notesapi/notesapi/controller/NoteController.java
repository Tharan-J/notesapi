package com.notesapi.notesapi.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/notes")
public class NoteController {

    // Stage 1: In-memory unstructured storage in the controller itself
    private final List<Map<String, Object>> notes = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getNotes(
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        // Filter logic inside the controller
        List<Map<String, Object>> filtered = notes.stream()
                .filter(note -> favorite == null || Objects.equals(note.get("favorite"), favorite))
                .collect(Collectors.toList());

        // Pagination logic inside the controller
        int start = page * size;
        if (start >= filtered.size()) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        int end = Math.min(start + size, filtered.size());
        List<Map<String, Object>> paginated = filtered.subList(start, end);

        return ResponseEntity.ok(paginated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getNoteById(@PathVariable Long id) {
        // Linear scan inside the controller
        Map<String, Object> foundNote = notes.stream()
                .filter(note -> Objects.equals(note.get("id"), id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        return ResponseEntity.ok(foundNote);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createNote(@RequestBody Map<String, Object> requestBody) {
        // Validation done manually inside controller
        String title = (String) requestBody.get("title");
        String content = (String) requestBody.get("content");
        
        if (title == null || title.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content is required");
        }

        Map<String, Object> newNote = new LinkedHashMap<>();
        newNote.put("id", idSequence.getAndIncrement());
        newNote.put("title", title);
        newNote.put("content", content);
        newNote.put("favorite", requestBody.getOrDefault("favorite", false));
        newNote.put("createdAt", LocalDateTime.now().toString());
        newNote.put("updatedAt", LocalDateTime.now().toString());

        notes.add(newNote);
        return ResponseEntity.status(HttpStatus.CREATED).body(newNote);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateNote(
            @PathVariable Long id, 
            @RequestBody Map<String, Object> requestBody) {
        
        Map<String, Object> foundNote = notes.stream()
                .filter(note -> Objects.equals(note.get("id"), id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        String title = (String) requestBody.get("title");
        String content = (String) requestBody.get("content");

        if (title == null || title.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content is required");
        }

        foundNote.put("title", title);
        foundNote.put("content", content);
        foundNote.put("favorite", requestBody.getOrDefault("favorite", foundNote.get("favorite")));
        foundNote.put("updatedAt", LocalDateTime.now().toString());

        return ResponseEntity.ok(foundNote);
    }

    @PatchMapping("/{id}/favorite")
    public ResponseEntity<Map<String, Object>> toggleFavorite(
            @PathVariable Long id,
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> foundNote = notes.stream()
                .filter(note -> Objects.equals(note.get("id"), id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));

        Boolean favorite = (Boolean) requestBody.get("favorite");
        if (favorite == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Favorite status is required");
        }

        foundNote.put("favorite", favorite);
        foundNote.put("updatedAt", LocalDateTime.now().toString());

        return ResponseEntity.ok(foundNote);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        boolean removed = notes.removeIf(note -> Objects.equals(note.get("id"), id));
        if (!removed) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
        }
        return ResponseEntity.noContent().build();
    }
}
