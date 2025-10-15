package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.models.Note;
import com.example.services.NoteService;


@ExtendWith(MockitoExtension.class)
public class NoteServiceMockTest {


    // Mock we dont use this
    // DataSource dataSource;
    @Mock
    Connection conn;
    @Mock
    PreparedStatement stmt;
    @Mock
    ResultSet resultSet;

    NoteService noteService;

    
    @BeforeEach
    public void setUp() throws Exception {
        
        noteService = new NoteService(conn);

        when(conn.prepareStatement(anyString())).thenReturn(stmt);
        when(stmt.executeQuery()).thenReturn(resultSet);
    }

    @Test
    public void mockGetNoteById() throws Exception {
    
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("id")).thenReturn(1L);
        when(resultSet.getString("title")).thenReturn("Test Note");
        when(resultSet.getString("content")).thenReturn("This is a test note.");
        when(resultSet.getTimestamp("created_at")).thenReturn(new Timestamp(System.currentTimeMillis()));

        Note note = noteService.getNoteById(1L);

        assertNotNull(note);
        assertEquals(1L, note.getNoteId());
        assertEquals("Test Note", note.getNoteTitle());
        assertEquals("This is a test note.", note.getNoteDescription());

        verify(conn).prepareStatement("SELECT * FROM note WHERE id = ?");
        verify(stmt).setLong(1, 1L);
        verify(stmt).executeQuery();
        verify(resultSet).next();
        assertEquals(note.getNoteId(), 1L);
        assertEquals(note.getNoteTitle(), "Test Note");
        assertEquals(note.getNoteDescription(), "This is a test note.");
    }

    @Test 
    public void mockCreateNote() throws Exception {
        Note note = new Note();

        note.setNoteTitle("TESTSSSS");
        note.setNoteDescription("Its a TEST note");

        noteService.createNote(note, 3L);

        verify(conn).prepareStatement("INSERT INTO note (user_id, title, content) VALUES (?, ?, ?)");

        verify(stmt).setLong(1, 3L);
        verify(stmt).setString(2, "TESTSSSS");
        verify(stmt).setString(3, "Its a TEST note");
        assertEquals(note.getNoteTitle(), "TESTSSSS");
        verify(stmt).executeUpdate();
    }
}
