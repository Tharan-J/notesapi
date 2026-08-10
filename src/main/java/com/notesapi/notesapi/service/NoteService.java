package com.notesapi.notesapi.service;

import com.notesapi.notesapi.model.Note;
import com.notesapi.notesapi.repository.NoteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service layer containing business logic and delegating to NoteRepository (for Stage 4).
 */
public class NoteService {

    // Stage 4: Service manually instantiates Repository using 'new'
    private final NoteRepository noteRepository = new NoteRepository();

    public List<Note> getNotes(Boolean favorite, int page, int size) {
        List<Note> allNotes = noteRepository.findAll();

        List<Note> filtered = allNotes.stream()
                .filter(note -> favorite == null || Objects.equals(note.getFavorite(), favorite))
                .collect(Collectors.toList());

        int start = page * size;
        if (start >= filtered.size()) {
            return Collections.emptyList();
        }
        int end = Math.min(start + size, filtered.size());
        return filtered.subList(start, end);
    }

    public Note getNoteById(Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
    }

    public Note createNote(Note requestNote) {
        if (requestNote.getTitle() == null || requestNote.getTitle().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (requestNote.getContent() == null || requestNote.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content is required");
        }

        requestNote.setFavorite(requestNote.getFavorite() != null ? requestNote.getFavorite() : false);
        requestNote.setCreatedAt(LocalDateTime.now());
        requestNote.setUpdatedAt(LocalDateTime.now());

        return noteRepository.save(requestNote);
    }

    public Note updateNote(Long id, Note requestNote) {
        Note foundNote = getNoteById(id);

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

        return noteRepository.save(foundNote);
    }

    public Note toggleFavorite(Long id, Boolean favorite) {
        Note foundNote = getNoteById(id);
        foundNote.setFavorite(favorite);
        foundNote.setUpdatedAt(LocalDateTime.now());
        return noteRepository.save(foundNote);
    }

    public void deleteNote(Long id) {
        boolean deleted = noteRepository.deleteById(id);
        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
        }
    }
}
