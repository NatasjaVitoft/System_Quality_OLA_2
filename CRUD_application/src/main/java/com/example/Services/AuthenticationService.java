package com.example.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.db.DBConnection;

public class AuthenticationService {


    // SKAL LIGE KIGGES PÅ

    public Long authenticateUser(io.javalin.http.Context ctx) throws SQLException {
        String authHeader = ctx.header("Authorization");
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            ctx.status(401).json("{\"error\":\"Missing or invalid Authorization header\"}");
            return null;
        }

        // Decode credentials
        String base64Credentials = authHeader.substring("Basic ".length());
        String credentials = new String(java.util.Base64.getDecoder().decode(base64Credentials));
        String[] values = credentials.split(":", 2);
        if (values.length != 2) {
            ctx.status(401).json("{\"error\":\"Invalid Authorization format\"}");
            return null;
        }

        String username = values[0];
        String password = values[1];

        // Hent Singleton-forbindelsen
        DBConnection db = DBConnection.getInstance();
        Connection conn = db.getConnection();

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.prepareStatement("SELECT id, password FROM user WHERE username=?");
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next() && rs.getString("password").equals(password)) {
                return rs.getLong("id");
            } else {
                ctx.status(401).json("{\"error\":\"Invalid credentials\"}");
                return null;
            }
        } finally {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
        }
    }
}
