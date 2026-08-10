package com.notesapi.notesapi.service;
import java.util.List;
import com.notesapi.notesapi.model.Note;
import com.notesapi.notesapi.repository.NoteRepository;

public class NoteService{

    private final NoteRepository repo = new NoteRepository();
    public List<Note> getAllNotes() {
        return repo.findAll();
    }
}