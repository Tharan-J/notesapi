package com.notesapi.notesapi.service;

import com.notesapi.notesapi.dto.NoteRequest;
import com.notesapi.notesapi.dto.NoteResponse;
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
 * Service layer orchestrating domain operations and converting between DTOs and entities.
 */
public class NoteService {

    private final NoteRepository noteRepository = new NoteRepository();

    public List<NoteResponse> getNotes(Boolean favorite, int page, int size) {
        List<Note> allNotes = noteRepository.findAll();

        List<Note> filtered = allNotes.stream()
                .filter(note -> favorite == null || Objects.equals(note.getFavorite(), favorite))
                .collect(Collectors.toList());

        int start = page * size;
        if (start >= filtered.size()) {
            return Collections.emptyList();
        }
        int end = Math.min(start + size, filtered.size());
        List<Note> paginated = filtered.subList(start, end);

        // Map domain objects to response DTOs
        return paginated.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public NoteResponse getNoteById(Long id) {
        Note note = findNoteById(id);
        return mapToResponse(note);
    }

    public NoteResponse createNote(NoteRequest request) {
        // Manual validation (to be improved in validation stage)
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content is required");
        }

        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setFavorite(request.getFavorite() != null ? request.getFavorite() : false);
        note.setCreatedAt(LocalDateTime.now());
        note.setUpdatedAt(LocalDateTime.now());

        Note savedNote = noteRepository.save(note);
        return mapToResponse(savedNote);
    }

    public NoteResponse updateNote(Long id, NoteRequest request) {
        Note foundNote = findNoteById(id);

        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Content is required");
        }

        foundNote.setTitle(request.getTitle());
        foundNote.setContent(request.getContent());
        if (request.getFavorite() != null) {
            foundNote.setFavorite(request.getFavorite());
        }
        foundNote.setUpdatedAt(LocalDateTime.now());

        Note updatedNote = noteRepository.save(foundNote);
        return mapToResponse(updatedNote);
    }

    public NoteResponse toggleFavorite(Long id, Boolean favorite) {
        Note foundNote = findNoteById(id);
        foundNote.setFavorite(favorite);
        foundNote.setUpdatedAt(LocalDateTime.now());

        Note updatedNote = noteRepository.save(foundNote);
        return mapToResponse(updatedNote);
    }

    public void deleteNote(Long id) {
        boolean deleted = noteRepository.deleteById(id);
        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
        }
    }

    // Helper method to find note entity by ID or throw exception
    private Note findNoteById(Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
    }

    // Manual mapping from domain Note to DTO NoteResponse
    private NoteResponse mapToResponse(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getFavorite(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
