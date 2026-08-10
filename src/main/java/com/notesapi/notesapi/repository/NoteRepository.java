package com.notesapi.notesapi.repository;

import com.notesapi.notesapi.model.Note;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repository layer managing in-memory storage of Note entities.
 * Annotated with @Repository to register as a Spring Bean.
 */
@Repository
public class NoteRepository {

    private final List<Note> notes = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public List<Note> findAll() {
        return notes;
    }

    public Optional<Note> findById(Long id) {
        return notes.stream()
                .filter(note -> note.getId().equals(id))
                .findFirst();
    }

    public Note save(Note note) {
        if (note.getId() == null) {
            note.setId(idSequence.getAndIncrement());
            notes.add(note);
        } else {
            int index = -1;
            for (int i = 0; i < notes.size(); i++) {
                if (notes.get(i).getId().equals(note.getId())) {
                    index = i;
                    break;
                }
            }
            if (index != -1) {
                notes.set(index, note);
            }
        }
        return note;
    }

    public boolean deleteById(Long id) {
        return notes.removeIf(note -> note.getId().equals(id));
    }
}
