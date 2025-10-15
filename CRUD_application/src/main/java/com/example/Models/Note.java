package com.example.models;

import java.sql.Timestamp;

public class Note {
    
    private Long noteId;
    private String noteTitle;
    private String noteDescription;
    private Timestamp createdAt;

    public Note() {

    }

    public Note(final Long noteId, String noteTitle, String noteDescription, Timestamp createdAt) {
        this.noteId = noteId;
        this.noteTitle = noteTitle;
        this.noteDescription = noteDescription;
        this.createdAt = createdAt;
    }

    public Long getNoteId() {
        return noteId;
    }

    public void setNoteId(final Long noteId) {
        this.noteId = noteId;
    }

    public String getNoteTitle() {
        return noteTitle;
    }

    public void setNoteTitle(String noteTitle) {
        this.noteTitle = noteTitle;
    }

    public String getNoteDescription() {
        return noteDescription;
    }

    public void setNoteDescription(String noteDescription) {
        this.noteDescription = noteDescription;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
