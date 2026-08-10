package com.notesapi.notesapi.controller;

import com.notesapi.notesapi.dto.FavoriteRequest;
import com.notesapi.notesapi.dto.NoteRequest;
import com.notesapi.notesapi.dto.NoteResponse;
import com.notesapi.notesapi.service.NoteService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notes")
public class NoteController {

    private static final Logger logger = LoggerFactory.getLogger(NoteController.class);
    private final NoteService noteService;

    // Constructor Injection (Spring automatically injects NoteService bean, no @Autowired required)
    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public ResponseEntity<List<NoteResponse>> getNotes(
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("Received request to fetch notes. Filters - favorite: {}, page: {}, size: {}", favorite, page, size);
        List<NoteResponse> notes = noteService.getNotes(favorite, page, size);
        logger.debug("Successfully fetched {} notes", notes.size());
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(@PathVariable Long id) {
        logger.info("Received request to fetch note with ID: {}", id);
        NoteResponse note = noteService.getNoteById(id);
        logger.debug("Successfully fetched note: {}", note.getTitle());
        return ResponseEntity.ok(note);
    }

    @PostMapping
    public ResponseEntity<NoteResponse> createNote(@Valid @RequestBody NoteRequest request) {
        logger.info("Received request to create a new note with title: '{}'", request.getTitle());
        NoteResponse createdNote = noteService.createNote(request);
        logger.info("Successfully created note with ID: {}", createdNote.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdNote);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> updateNote(@PathVariable Long id, @Valid @RequestBody NoteRequest request) {
        logger.info("Received request to update note with ID: {}", id);
        NoteResponse updatedNote = noteService.updateNote(id, request);
        logger.info("Successfully updated note with ID: {}", updatedNote.getId());
        return ResponseEntity.ok(updatedNote);
    }

    @PatchMapping("/{id}/favorite")
    public ResponseEntity<NoteResponse> toggleFavorite(
            @PathVariable Long id, 
            @Valid @RequestBody FavoriteRequest request) {
        
        logger.info("Received request to update favorite status to {} for note with ID: {}", request.getFavorite(), id);
        NoteResponse updatedNote = noteService.toggleFavorite(id, request.getFavorite());
        logger.info("Successfully updated favorite status for note with ID: {}", updatedNote.getId());
        return ResponseEntity.ok(updatedNote);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        logger.info("Received request to delete note with ID: {}", id);
        noteService.deleteNote(id);
        logger.info("Successfully deleted note with ID: {}", id);
        return ResponseEntity.noContent().build();
    }
}
