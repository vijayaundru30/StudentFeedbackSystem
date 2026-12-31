package com.ucen.feedback.dao;

import com.ucen.feedback.model.Feedback;
import com.ucen.feedback.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object: every SQL statement of the application lives here.
 * All queries use PreparedStatement (prevents SQL injection) and every
 * connection is closed by try-with-resources.
 */
public class FeedbackDAO {

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    /** Per-course summary row for the summary page. */
    public static class CourseSummary {
        private final String course;
        private final String faculty;
        private final int responses;
        private final double averageRating;

        public CourseSummary(String course, String faculty, int responses, double averageRating) {
            this.course = course;
            this.faculty = faculty;
            this.responses = responses;
            this.averageRating = averageRating;
        }
        public String getCourse() { return course; }
        public String getFaculty() { return faculty; }
        public int getResponses() { return responses; }
        public double getAverageRating() { return averageRating; }
    }

    /**
     * Saves a feedback submission (and the student, if new) in one transaction.
     *
     * @return true if saved, false if this student already gave feedback
     *         for the same course and faculty
     */
    public boolean save(Feedback fb) throws SQLException {
        String upsertStudent =
                "INSERT INTO students (roll_no, name, email) VALUES (?, ?, ?) "
              + "ON DUPLICATE KEY UPDATE name = VALUES(name), email = VALUES(email), "
              + "student_id = LAST_INSERT_ID(student_id)";
        String insertFeedback =
                "INSERT INTO feedback (student_id, course, faculty, teaching, content, "
              + "interaction, overall, comments) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int studentId;
                try (PreparedStatement ps = con.prepareStatement(upsertStudent, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, fb.getRollNo().trim().toUpperCase());
                    ps.setString(2, fb.getStudentName().trim());
                    ps.setString(3, fb.getEmail().trim());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not obtain student id.");
                        }
                        studentId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insertFeedback)) {
                    ps.setInt(1, studentId);
                    ps.setString(2, fb.getCourse().trim());
                    ps.setString(3, fb.getFaculty().trim());
                    ps.setInt(4, fb.getTeaching());
                    ps.setInt(5, fb.getContent());
                    ps.setInt(6, fb.getInteraction());
                    ps.setInt(7, fb.getOverall());
                    String comments = fb.getComments() == null ? "" : fb.getComments().trim();
                    ps.setString(8, comments);
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                    return false; // repeated entry
                }
                throw e;
            }
        }
    }

    /** All feedback rows joined with the student, newest first. */
    public List<Feedback> findAll() throws SQLException {
        String sql = "SELECT f.feedback_id, s.roll_no, s.name, s.email, f.course, f.faculty, "
                   + "f.teaching, f.content, f.interaction, f.overall, f.comments, f.submitted_on "
                   + "FROM feedback f JOIN students s ON s.student_id = f.student_id "
                   + "ORDER BY f.submitted_on DESC, f.feedback_id DESC";
        List<Feedback> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Feedback fb = new Feedback(
                        rs.getString("roll_no"), rs.getString("name"), rs.getString("email"),
                        rs.getString("course"), rs.getString("faculty"),
                        rs.getInt("teaching"), rs.getInt("content"),
                        rs.getInt("interaction"), rs.getInt("overall"),
                        rs.getString("comments"));
                fb.setFeedbackId(rs.getInt("feedback_id"));
                fb.setSubmittedOn(rs.getTimestamp("submitted_on"));
                list.add(fb);
            }
        }
        return list;
    }

    /** Average rating (mean of the four parameters) for every course + faculty. */
    public List<CourseSummary> getCourseSummaries() throws SQLException {
        String sql = "SELECT course, faculty, COUNT(*) AS responses, "
                   + "AVG((teaching + content + interaction + overall) / 4) AS avg_rating "
                   + "FROM feedback GROUP BY course, faculty ORDER BY avg_rating DESC, course";
        List<CourseSummary> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double avg = Math.round(rs.getDouble("avg_rating") * 100.0) / 100.0;
                list.add(new CourseSummary(rs.getString("course"), rs.getString("faculty"),
                        rs.getInt("responses"), avg));
            }
        }
        return list;
    }
}
