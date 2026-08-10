package com.notesapi.notesapi.repository;

import java.util.List;

import com.notesapi.notesapi.model.Note;

public class NoteRepository {
    public List<Note> findAll(){
        Note note1 = new Note(
            1L, 
            "Note 1", 
            "This is the content of Note 1");
        Note note2 = new Note(
            2L, 
            "Note 2", 
            "This is the content of Note 2");
        return List.of(note1, note2);  
    }
}
