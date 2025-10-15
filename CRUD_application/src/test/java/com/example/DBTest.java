package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.models.Note;
import com.example.services.NoteService;


public class DBTest {

    private static Connection conn;
    private static NoteService noteService;

    @BeforeAll
    public static void setup() throws Exception {

        conn = DriverManager.getConnection("jdbc:sqlite::memory:");
        Statement stmt = conn.createStatement();

        stmt.execute("CREATE TABLE user (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "username VARCHAR(100) NOT NULL UNIQUE, " +
                     "password VARCHAR(255) NOT NULL, " +
                     "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                     ");");

 
        stmt.execute("INSERT INTO user (username, password) VALUES ('test','test12345');");


        stmt.execute("CREATE TABLE note (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "user_id INTEGER NOT NULL, " +
                     "title VARCHAR(255) NOT NULL, " +
                     "content TEXT NOT NULL, " +
                     "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                     "FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE" +
                     ");");

        noteService = new NoteService(conn);
    }
    
    @BeforeEach
    public void insertSampleNote() throws Exception {
        conn.createStatement().execute("DELETE FROM note");
        conn.createStatement().execute("INSERT INTO note (user_id, title, content) VALUES (1, 'TEST', 'TEST')");
    }

    @Test
    public void testGetNoteById() {
        Long noteId = 1L; 
        assert(noteService.getNoteById(noteId) != null);
    }

    @Test
    public void testGetAllNotes() {
        assert(!noteService.getAllNotes().isEmpty());
    }

    @Test
    public void deleteNote() {
        Long noteId = 1L; 
        noteService.deleteNoteById(noteId);
        assert(noteService.getNoteById(noteId) == null);
    }

    @Test
    public void testIsTitleUniqueForUser() {

        // Create a note for user 1
        Note note = new Note();
        note.setNoteTitle("TEST");
        note.setNoteDescription("TEST");
        noteService.createNote(note, 1L);

        // Check for user 1 → should NOT be unique
        boolean uniqueForUser1 = noteService.isTitleUniqueForUser("TEST", 1L);
        assert !uniqueForUser1; // false, because title exists

        // Check for user 2 → should be unique
        boolean uniqueForUser2 = noteService.isTitleUniqueForUser("TEST", 2L);
        assert uniqueForUser2; // true, because different user
    }
}

