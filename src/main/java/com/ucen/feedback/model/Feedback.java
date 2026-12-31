package com.ucen.feedback.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Model class for one feedback submission.
 * Uses encapsulation (private fields + getters/setters) and carries its own
 * validation rules so the same checks run on the server as in validate.js.
 */
public class Feedback {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern ROLL_NO = Pattern.compile("^[A-Za-z0-9]{3,20}$");

    private int feedbackId;
    private String rollNo;
    private String studentName;
    private String email;
    private String course;
    private String faculty;
    private int teaching;
    private int content;
    private int interaction;
    private int overall;
    private String comments;
    private Timestamp submittedOn;

    public Feedback() { }

    public Feedback(String rollNo, String studentName, String email, String course, String faculty,
                    int teaching, int content, int interaction, int overall, String comments) {
        this.rollNo = rollNo;
        this.studentName = studentName;
        this.email = email;
        this.course = course;
        this.faculty = faculty;
        this.teaching = teaching;
        this.content = content;
        this.interaction = interaction;
        this.overall = overall;
        this.comments = comments;
    }

    /** Server-side validation. Returns a list of messages; empty list means valid. */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();

        if (isBlank(studentName)) {
            errors.add("Name is required.");
        } else if (studentName.trim().length() > 80) {
            errors.add("Name must be at most 80 characters.");
        }
        if (isBlank(rollNo)) {
            errors.add("Roll number is required.");
        } else if (!ROLL_NO.matcher(rollNo.trim()).matches()) {
            errors.add("Roll number must be 3-20 letters or digits.");
        }
        if (isBlank(email)) {
            errors.add("Email is required.");
        } else if (!EMAIL.matcher(email.trim()).matches()) {
            errors.add("Email address is not valid.");
        }
        if (isBlank(course)) {
            errors.add("Please select a course.");
        }
        if (isBlank(faculty)) {
            errors.add("Please select a faculty member.");
        }
        checkRating("Teaching", teaching, errors);
        checkRating("Course content", content, errors);
        checkRating("Interaction", interaction, errors);
        checkRating("Overall experience", overall, errors);

        if (comments != null && comments.length() > 1000) {
            errors.add("Comments must be at most 1000 characters.");
        }
        return errors;
    }

    private static void checkRating(String label, int value, List<String> errors) {
        if (value < 1 || value > 5) {
            errors.add(label + " rating must be between 1 and 5.");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** Average of the four rating parameters, rounded to two decimals. */
    public double getAverageRating() {
        double avg = (teaching + content + interaction + overall) / 4.0;
        return Math.round(avg * 100.0) / 100.0;
    }

    // ---- getters and setters ----
    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public int getTeaching() { return teaching; }
    public void setTeaching(int teaching) { this.teaching = teaching; }

    public int getContent() { return content; }
    public void setContent(int content) { this.content = content; }

    public int getInteraction() { return interaction; }
    public void setInteraction(int interaction) { this.interaction = interaction; }

    public int getOverall() { return overall; }
    public void setOverall(int overall) { this.overall = overall; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public Timestamp getSubmittedOn() { return submittedOn; }
    public void setSubmittedOn(Timestamp submittedOn) { this.submittedOn = submittedOn; }
}
