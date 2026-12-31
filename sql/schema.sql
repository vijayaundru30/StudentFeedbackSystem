-- Student Feedback System : database script
-- Run with:  mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS feedback_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE feedback_db;

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    roll_no    VARCHAR(20)  NOT NULL UNIQUE,
    name       VARCHAR(80)  NOT NULL,
    email      VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS feedback (
    feedback_id  INT PRIMARY KEY AUTO_INCREMENT,
    student_id   INT         NOT NULL,
    course       VARCHAR(60) NOT NULL,
    faculty      VARCHAR(60) NOT NULL,
    teaching     INT CHECK (teaching    BETWEEN 1 AND 5),
    content      INT CHECK (content     BETWEEN 1 AND 5),
    interaction  INT CHECK (interaction BETWEEN 1 AND 5),
    overall      INT CHECK (overall     BETWEEN 1 AND 5),
    comments     TEXT,
    submitted_on TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    -- one feedback per student per course + faculty (stops repeated entries)
    UNIQUE KEY uq_student_course (student_id, course, faculty)
);

-- Administrator accounts (passwords are stored as PBKDF2 hashes, never in plain text).
-- Create your admin with:  java -cp target/classes com.ucen.feedback.util.PasswordHasher <username> <password>
-- and run the INSERT statement it prints.
CREATE TABLE IF NOT EXISTS admins (
    admin_id      INT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_on    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Optional sample data so the view / summary pages are not empty on first run
INSERT IGNORE INTO students (roll_no, name, email) VALUES
    ('21CS001', 'Anitha K',  'anitha@example.com'),
    ('21CS002', 'Ravi Teja', 'ravi@example.com');

INSERT IGNORE INTO feedback (student_id, course, faculty, teaching, content, interaction, overall, comments) VALUES
    (1, 'Java Programming', 'Dr. Sharma', 5, 4, 5, 5, 'Very clear explanations.'),
    (2, 'Java Programming', 'Dr. Sharma', 4, 4, 4, 4, 'Good pace, more examples please.');
