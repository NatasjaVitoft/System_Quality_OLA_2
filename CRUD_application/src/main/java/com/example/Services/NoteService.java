package com.example.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.Main;
import com.example.db.DBConnection;
import com.example.models.Note;

public class NoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    // Singleton - forbindelsen 
    DBConnection dbConn = DBConnection.getInstance();
    Connection conn = dbConn.getConnection();

    // Empty default constructor
    public NoteService() {
    }

    // A constructor for test purposes with SQL lite in-memory database
    public NoteService(Connection conn) {
        this.conn = conn;
    }

    // CREATE
    public void createNote(Note note, Long userId) {


        isNoteValid(note); 
        isTitleUniqueForUser(note.getNoteTitle(), userId);
        isTileValidLength(note.getNoteTitle());

        String queryString = "INSERT INTO note (user_id, title, content) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(queryString)) {

            pstmt.setLong(1, userId); 
            pstmt.setString(2, note.getNoteTitle());
            pstmt.setString(3, note.getNoteDescription());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            LOGGER.error("{}", e.getMessage());
        }
    }

    // READ
    public Note getNoteById(Long id) {
        String queryString = "SELECT * FROM note WHERE id = ?";
        Note note = null;

        try(PreparedStatement pstmt = conn.prepareStatement(queryString)) {

            pstmt.setLong(1, id);
            ResultSet resultSet = pstmt.executeQuery();

            if (resultSet.next()) {
                note = new Note(
                    resultSet.getLong("id"),
                    resultSet.getString("title"),
                    resultSet.getString("content"),
                    resultSet.getTimestamp("created_at")
                );
            }

        } catch (SQLException e) {
            LOGGER.error("Value: {}", e.getMessage());
        }

        return note;
    }

    // Validate note is not empty

    public void isNoteValid(Note note) {
        if (note.getNoteTitle() == null || note.getNoteTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title is empty");
        }
        if (note.getNoteDescription() == null || note.getNoteDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is empty");
        }
    }

    // UPDATE

    public void updateNote(Note note) {
        
        isNoteValid(note);

        String queryString = "UPDATE note SET title = ?, content = ? WHERE id = ?";

        try(PreparedStatement pstmt = conn.prepareStatement(queryString)) {

            pstmt.setString(1, note.getNoteTitle());
            pstmt.setString(2, note.getNoteDescription());
            pstmt.setLong(3, note.getNoteId());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            LOGGER.error("Value: {}", e.getMessage());
        }
    }


    // DELETE
    public void deleteNoteById(Long id) {
        String queryString = "DELETE FROM note WHERE id = ?";

        try(PreparedStatement pstmt = conn.prepareStatement(queryString)) {

            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            LOGGER.error("Value: {}", e.getMessage());
        }
    }


    // GET ALL NODES

    public List<Note> getAllNotes() {
        String queryString = "SELECT * FROM note";
        List<Note> notes = new ArrayList<>();

        try(PreparedStatement pstmt = conn.prepareStatement(queryString);
            ResultSet resultSet = pstmt.executeQuery()) {

            while (resultSet.next()) {
                Note note = new Note(
                    resultSet.getLong("id"),
                    resultSet.getString("title"),
                    resultSet.getString("content"),
                    resultSet.getTimestamp("created_at")
                );
                notes.add(note);
            }

        } catch (SQLException e) {
            LOGGER.error("Value: {}", e.getMessage());
        }

        return notes;
    }

    // Check Unqiue Title for User  (extra business rule)

    public boolean isTitleUniqueForUser(String title, Long userId) {
        
        String queryString = "SELECT COUNT(*) AS count FROM note WHERE title = ? AND user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(queryString)) {
            pstmt.setString(1, title);
            pstmt.setLong(2, userId);
            ResultSet resultSet = pstmt.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("count") == 0; 
            }
        } catch (SQLException e) {
            LOGGER.error("Value: {}", e.getMessage());
        }
        return false; 
    }

    // Check length of title (extra business rule) 

    public boolean isTileValidLength(String title) {

        if (title != null && title.length() <= 20) {
            return true;
        } else {
            throw new IllegalArgumentException("Title is too long or null");
        }
    }

    // Only 5 notes pr user (extra business rule)

    public boolean canUserCreateMoreNotes(Long userId) {
        String queryString = "SELECT COUNT(*) AS count FROM note WHERE user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(queryString)) {
            pstmt.setLong(1, userId);
            ResultSet resultSet = pstmt.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("count") <= 5; 
            }
        } catch (SQLException e) {
            LOGGER.error("Value: {}", e.getMessage());
        }
        return false; 
    }
}

