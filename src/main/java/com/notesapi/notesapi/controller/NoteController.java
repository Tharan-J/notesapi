package com.notesapi.notesapi.controller;

import org.springframework.web.bind.annotation.RestController;
import com.notesapi.notesapi.model.Note;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import com.notesapi.notesapi.service.NoteService;

@RestController
public class NoteController {
    @GetMapping("/notes")
    public List<Note> getNotes() {
        NoteService noteService = new NoteService();
        return noteService.getAllNotes(); 
    }   
}
