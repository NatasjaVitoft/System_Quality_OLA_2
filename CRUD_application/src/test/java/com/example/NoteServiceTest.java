package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.example.models.Note;
import com.example.services.NoteService;

public class NoteServiceTest {

    // Test if the note is valid

    @Test
    public void testIsNoteValid() {
        NoteService noteService = new NoteService();
        Note note = new Note();
        note.setNoteTitle("");
        note.setNoteDescription("Test");

    Exception exception = assertThrows(IllegalArgumentException.class, () -> {
        noteService.isNoteValid(note);
    });

    assertEquals("Title is empty", exception.getMessage());
    } 

    // Test if title is valid

    // SKAL LIGE ÆNDRES
    @Test
    public void testTitleIsTooLong() {
        NoteService noteService = new NoteService();
        Note note = new Note();
        note.setNoteTitle("TEST TEST TEST TEST TEST TEST TEST TEST TEST TEST TEST TEST TEST TEST TEST TEST");
        note.setNoteDescription("Test");
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            noteService.isTileValidLength(note.getNoteTitle());
        });
        assertEquals("Title is too long or null", exception.getMessage());
    }


    // Test title is too long
    @Test
    public void testTitleJustEnough() {

        NoteService noteService = new NoteService();

        String longTitle = "TEST TEST TEST TEST TES";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            noteService.isTileValidLength(longTitle);
        });

        assertEquals("Title is too long or null", exception.getMessage());
    }

    @Test
    public void testLengthIsValid() {
        NoteService noteService = new NoteService();

        String validTitle = "TEST TEST TEST TEST";

        try {
            noteService.isTileValidLength(validTitle);
        } catch (IllegalArgumentException e) {
            assert false;
        }
    }
}
