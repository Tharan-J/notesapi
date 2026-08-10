package com.notesapi.notesapi.exception;

/**
 * Custom runtime exception thrown when a requested note cannot be found.
 * Decouples business logic from HTTP status codes.
 */
public class NoteNotFoundException extends RuntimeException {
    
    public NoteNotFoundException(Long id) {
        super("Note with ID " + id + " was not found");
    }
}
