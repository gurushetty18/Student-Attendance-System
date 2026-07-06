-- =====================================================================
-- Student Attendance Management System - Reference Schema
--
-- You do NOT have to run this manually: application.properties has
-- spring.jpa.hibernate.ddl-auto=update, so Hibernate will create these
-- tables automatically the first time you run the app.
--
-- Run this file in MySQL Workbench only if you prefer to create the
-- schema yourself ahead of time (e.g. to review/adjust column types).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS attendance_db;
USE attendance_db;

CREATE TABLE IF NOT EXISTS students (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    roll_number   VARCHAR(255) NOT NULL UNIQUE,
    class_name    VARCHAR(255) NOT NULL,
    email         VARCHAR(255),
    phone         VARCHAR(50),
    photo_path    VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS attendance (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id       BIGINT NOT NULL,
    attendance_date  DATE NOT NULL,
    status           VARCHAR(10) NOT NULL, -- PRESENT | ABSENT | LATE
    CONSTRAINT fk_attendance_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE,
    CONSTRAINT uq_student_date UNIQUE (student_id, attendance_date)
);
