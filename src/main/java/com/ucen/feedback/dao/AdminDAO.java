package com.ucen.feedback.dao;

import com.ucen.feedback.util.DBConnection;
import com.ucen.feedback.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Checks administrator logins against the admins table. */
public class AdminDAO {

    // Used when the username does not exist, so a wrong user and a wrong
    // password take about the same time (does not reveal which usernames exist).
    private static final String DUMMY_HASH = PasswordHasher.hash("not-a-real-password");

    public boolean authenticate(String username, String password) throws SQLException {
        String sql = "SELECT password_hash FROM admins WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return PasswordHasher.verify(password, rs.getString("password_hash"));
                }
            }
        }
        PasswordHasher.verify(password, DUMMY_HASH);
        return false;
    }
}
