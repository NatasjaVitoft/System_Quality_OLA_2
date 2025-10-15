package com.example.controllers;

import java.util.List;

import com.example.models.Note;
import com.example.services.AuthenticationService;
import com.example.services.NoteService;

import io.javalin.Javalin;

public class NoteController {

    private final NoteService noteService = new NoteService(); 
    private final AuthenticationService as = new AuthenticationService();

    // Empty constructor

    public NoteController() {}

    public void registerRoutes(final Javalin app) {

        // Home
        app.post("/", ctx -> {
            ctx.result("Notes");
        });

        // Create Note
        app.post("/api/notes", ctx -> {
            Long userId = as.authenticateUser(ctx);
            if (userId == null) {
                return;
            }

            Note note = ctx.bodyAsClass(Note.class);
            noteService.createNote(note, userId);
            ctx.status(201).json("{\"message\":\"Note created\"}");
        });

        // Get all notes
        app.get("/api/notes", ctx -> {
            List<Note> notes = noteService.getAllNotes();
            ctx.json(notes);
        });

        // Get note by ID
        app.get("/api/notes/{id}", ctx -> {
            Long noteId = Long.valueOf(ctx.pathParam("id"));
            Note note = noteService.getNoteById(noteId);
            if (note != null) {
                ctx.json(note);
            } else {
                ctx.status(404).json("{\"error\":\"Note not found\"}");
            }
        });

        // Update note
        app.put("/api/notes/{id}", ctx -> {
            Long noteId = Long.valueOf(ctx.pathParam("id"));
            Note note = ctx.bodyAsClass(Note.class);
            note.setNoteId(noteId);
            noteService.updateNote(note);
            ctx.json("{\"message\":\"Note updated\"}");
        });

        // Delete note
        app.delete("/api/notes/{id}", ctx -> {
            Long noteId = Long.valueOf(ctx.pathParam("id"));
            noteService.deleteNoteById(noteId);
            ctx.json("{\"message\":\"Note deleted\"}");
        });
    }
}
