package com.notesapi.notesapi.controller;

import com.notesapi.notesapi.model.Note;
import com.notesapi.notesapi.service.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notes")
public class NoteController {

    // Stage 3: Controller manually instantiates Service using 'new'
    private final NoteService noteService = new NoteService();

    @GetMapping
    public ResponseEntity<List<Note>> getNotes(
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Note> notes = noteService.getNotes(favorite, page, size);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getNoteById(@PathVariable Long id) {
        Note note = noteService.getNoteById(id);
        return ResponseEntity.ok(note);
    }

    @PostMapping
    public ResponseEntity<Note> createNote(@RequestBody Note requestNote) {
        Note createdNote = noteService.createNote(requestNote);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdNote);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@PathVariable Long id, @RequestBody Note requestNote) {
        Note updatedNote = noteService.updateNote(id, requestNote);
        return ResponseEntity.ok(updatedNote);
    }

    @PatchMapping("/{id}/favorite")
    public ResponseEntity<Note> toggleFavorite(@PathVariable Long id, @RequestBody Note requestNote) {
        Note updatedNote = noteService.toggleFavorite(id, requestNote.getFavorite());
        return ResponseEntity.ok(updatedNote);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }
}
