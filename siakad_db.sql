-- =====================================================
-- SIAKAD - MySQL (8.0.16+ disarankan, agar CHECK aktif)
-- =====================================================

CREATE DATABASE IF NOT EXISTS siakad_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE siakad_db;

-- -----------------------------------------------------
-- Users
-- password_hash diisi HASH dari aplikasi (bcrypt/argon2),
-- bukan password asli.
-- -----------------------------------------------------
CREATE TABLE Users (
  id_user       INT UNSIGNED NOT NULL AUTO_INCREMENT,
  username      VARCHAR(20)  NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('admin','lecturer','student') NOT NULL,
  PRIMARY KEY (id_user),
  UNIQUE KEY Users_username_UN (username)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Faculty
-- -----------------------------------------------------
CREATE TABLE Faculty (
  id_faculty INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code       VARCHAR(20)  NOT NULL,
  name       VARCHAR(100) NOT NULL,
  PRIMARY KEY (id_faculty),
  UNIQUE KEY Faculty_code_UN (code)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Programs (PK komposit sesuai ERD)
-- -----------------------------------------------------
CREATE TABLE Programs (
  id_program INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code       VARCHAR(20)  NOT NULL,
  name       VARCHAR(100) NOT NULL,
  id_faculty INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_program, id_faculty),
  UNIQUE KEY Programs_code_UN (code),
  CONSTRAINT Programs_Faculty_FK
    FOREIGN KEY (id_faculty) REFERENCES Faculty (id_faculty)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Semesters
-- -----------------------------------------------------
CREATE TABLE Semesters (
  id_semester   INT UNSIGNED NOT NULL AUTO_INCREMENT,
  academic_year VARCHAR(20)  NOT NULL,              -- contoh: 2025/2026
  start_date    DATE NULL,
  end_date      DATE NULL,
  academic_term ENUM('Ganjil','Genap','Pendek') NOT NULL,
  PRIMARY KEY (id_semester),
  UNIQUE KEY Semesters_year_term_UN (academic_year, academic_term)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Room
-- -----------------------------------------------------
CREATE TABLE Room (
  id_room  INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code     VARCHAR(100) NOT NULL,
  location VARCHAR(100) NULL,
  capacity INT UNSIGNED NULL,
  PRIMARY KEY (id_room),
  UNIQUE KEY Room_code_UN (code)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Students (1 akun user = 1 mahasiswa)
-- gpa berupa huruf mutu, sesuai kampus
-- -----------------------------------------------------
CREATE TABLE Students (
  id_student INT UNSIGNED NOT NULL AUTO_INCREMENT,
  number     VARCHAR(20)  NOT NULL,                 -- NIM
  name       VARCHAR(100) NOT NULL,
  gpa        CHAR(2) NULL,
  id_program INT UNSIGNED NOT NULL,
  id_faculty INT UNSIGNED NOT NULL,
  id_user    INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_student),
  UNIQUE KEY Students_number_UN (number),
  UNIQUE KEY Students_Users_UN (id_user),
  CONSTRAINT Students_Programs_FK
    FOREIGN KEY (id_program, id_faculty) REFERENCES Programs (id_program, id_faculty),
  CONSTRAINT Students_Users_FK
    FOREIGN KEY (id_user) REFERENCES Users (id_user)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Lecturers (1 akun user = 1 dosen)
-- -----------------------------------------------------
CREATE TABLE Lecturers (
  id_lecturer INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code        VARCHAR(10)  NOT NULL,
  name        VARCHAR(100) NULL,
  id_program  INT UNSIGNED NOT NULL,
  id_faculty  INT UNSIGNED NOT NULL,
  id_user     INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_lecturer),
  UNIQUE KEY Lecturers_code_UN (code),
  UNIQUE KEY Lecturers_Users_UN (id_user),
  CONSTRAINT Lecturers_Programs_FK
    FOREIGN KEY (id_program, id_faculty) REFERENCES Programs (id_program, id_faculty),
  CONSTRAINT Lecturers_Users_FK
    FOREIGN KEY (id_user) REFERENCES Users (id_user)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- admin (1 akun user = 1 admin)
-- -----------------------------------------------------
CREATE TABLE `admin` (
  id_admin INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code     VARCHAR(10)  NOT NULL,
  name     VARCHAR(100) NULL,
  id_user  INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_admin),
  UNIQUE KEY admin_code_UN (code),
  UNIQUE KEY admin_Users_UN (id_user),
  CONSTRAINT admin_Users_FK
    FOREIGN KEY (id_user) REFERENCES Users (id_user)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Subjects (PK komposit sesuai ERD)
-- -----------------------------------------------------
CREATE TABLE Subjects (
  id_subject INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code       VARCHAR(10)  NOT NULL,
  name       VARCHAR(100) NULL,
  credit     TINYINT UNSIGNED NULL,
  id_program INT UNSIGNED NOT NULL,
  id_faculty INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_subject, id_program, id_faculty),
  UNIQUE KEY Subjects_code_UN (code),
  CONSTRAINT Subjects_Programs_FK
    FOREIGN KEY (id_program, id_faculty) REFERENCES Programs (id_program, id_faculty)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Schedules
-- start_hour / end_hour: INTEGER sesuai ERD (mis. 8 dan 10)
-- -----------------------------------------------------
CREATE TABLE Schedules (
  id_schedule INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code        VARCHAR(10)  NOT NULL,
  day         ENUM('Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday') NOT NULL,
  start_hour  INT NOT NULL,
  end_hour    INT NOT NULL,
  registration_status ENUM('Open','Closed') NOT NULL,
  quota INT UNSIGNED NULL,
  id_subject  INT UNSIGNED NOT NULL,
  id_program  INT UNSIGNED NOT NULL,
  id_faculty  INT UNSIGNED NOT NULL,
  id_lecturer INT UNSIGNED NOT NULL,
  id_room     INT UNSIGNED NOT NULL,
  id_semester INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_schedule),
  UNIQUE KEY Schedules_code_UN (code),
  CONSTRAINT Schedules_hours_CK CHECK (end_hour > start_hour),
  CONSTRAINT Schedules_Subjects_FK
    FOREIGN KEY (id_subject, id_program, id_faculty)
    REFERENCES Subjects (id_subject, id_program, id_faculty),
  CONSTRAINT Schedules_Lecturers_FK
    FOREIGN KEY (id_lecturer) REFERENCES Lecturers (id_lecturer),
  CONSTRAINT Schedules_Room_FK
    FOREIGN KEY (id_room) REFERENCES Room (id_room),
  CONSTRAINT Schedules_Semesters_FK
    FOREIGN KEY (id_semester) REFERENCES Semesters (id_semester)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Student_Cards / KST (1 kartu per mahasiswa per semester)
-- char_semester = IPS dalam huruf; berisi enrollment semester itu
-- -----------------------------------------------------
CREATE TABLE Student_Cards (
  id_card       INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code          VARCHAR(10) NULL,
  char_semester CHAR(2) NULL,
  id_student    INT UNSIGNED NOT NULL,
  id_semester   INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_card),
  UNIQUE KEY Student_Cards_semester_student_UN (id_semester, id_student),
  CONSTRAINT Student_Cards_Students_FK
    FOREIGN KEY (id_student) REFERENCES Students (id_student),
  CONSTRAINT Student_Cards_Semesters_FK
    FOREIGN KEY (id_semester) REFERENCES Semesters (id_semester)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Enrollments
-- -----------------------------------------------------
CREATE TABLE Enrollments (
  id_enrollment INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_student    INT UNSIGNED NOT NULL,
  id_schedule   INT UNSIGNED NOT NULL,
  id_card       INT UNSIGNED NOT NULL,   -- kartu semester (KST); semesternya harus sama dengan semester jadwal
  PRIMARY KEY (id_enrollment),
  UNIQUE KEY Enrollments_student_schedule_UN (id_student, id_schedule),
  CONSTRAINT Enrollments_Students_FK
    FOREIGN KEY (id_student) REFERENCES Students (id_student),
  CONSTRAINT Enrollments_Schedules_FK
    FOREIGN KEY (id_schedule) REFERENCES Schedules (id_schedule),
  CONSTRAINT Enrollments_Student_Cards_FK
    FOREIGN KEY (id_card) REFERENCES Student_Cards (id_card)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Grades (1 enrollment = 1 nilai)
-- -----------------------------------------------------
CREATE TABLE Grades (
  id_grade      INT UNSIGNED NOT NULL AUTO_INCREMENT,
  end_grade     DOUBLE NULL,
  char_grade    CHAR(2) NULL,
  id_enrollment INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_grade),
  UNIQUE KEY Grades_Enrollments_UN (id_enrollment),
  CONSTRAINT Grades_Enrollments_FK
    FOREIGN KEY (id_enrollment) REFERENCES Enrollments (id_enrollment)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Tasks
-- -----------------------------------------------------
CREATE TABLE Tasks (
  id_task     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code        VARCHAR(10)  NOT NULL,
  name        VARCHAR(100) NULL,
  description VARCHAR(500) NULL,
  deadline    DATE NULL,
  weight      DOUBLE UNSIGNED NOT NULL DEFAULT 1,
  id_schedule INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_task),
  UNIQUE KEY Tasks_code_UN (code),
  CONSTRAINT Tasks_Schedules_FK
    FOREIGN KEY (id_schedule) REFERENCES Schedules (id_schedule)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- Task_Detail
-- -----------------------------------------------------
CREATE TABLE Task_Detail (
  id_taskdetail INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_enrollment INT UNSIGNED NOT NULL,
  id_task       INT UNSIGNED NOT NULL,
  submitted_at  DATE NULL,
  score         INT NULL,
  PRIMARY KEY (id_taskdetail),
  UNIQUE KEY Task_Detail_enrollment_task_UN (id_enrollment, id_task),
  CONSTRAINT Task_Detail_Enrollments_FK
    FOREIGN KEY (id_enrollment) REFERENCES Enrollments (id_enrollment),
  CONSTRAINT Task_Detail_Tasks_FK
    FOREIGN KEY (id_task) REFERENCES Tasks (id_task)
    ON DELETE CASCADE
) ENGINE=InnoDB;


-- =====================================================
-- DATA DUMMY (sedikit, tetapi mencakup semua alur)
-- Semua password dummy = password123 (hash bcrypt, awalan $2a$ agar cocok dengan jBCrypt)
-- Login: adm01 / dsn01 / dsn02 / mhs01 / mhs02
-- =====================================================

INSERT INTO Users (id_user, username, password_hash, role) VALUES
(1, 'adm01', '$2a$12$CvuJTwYCLFuAXRm1kMm1WOSbOK/2TANcpawoWjOOZG6u5mgl3v7o2', 'admin'),
(2, 'dsn01', '$2a$12$CvuJTwYCLFuAXRm1kMm1WOSbOK/2TANcpawoWjOOZG6u5mgl3v7o2', 'lecturer'),
(3, 'dsn02', '$2a$12$CvuJTwYCLFuAXRm1kMm1WOSbOK/2TANcpawoWjOOZG6u5mgl3v7o2', 'lecturer'),
(4, 'mhs01', '$2a$12$CvuJTwYCLFuAXRm1kMm1WOSbOK/2TANcpawoWjOOZG6u5mgl3v7o2', 'student'),
(5, 'mhs02', '$2a$12$CvuJTwYCLFuAXRm1kMm1WOSbOK/2TANcpawoWjOOZG6u5mgl3v7o2', 'student');

INSERT INTO Faculty (id_faculty, code, name) VALUES
(1, 'FTI', 'Fakultas Teknologi Informasi');

INSERT INTO Programs (id_program, code, name, id_faculty) VALUES
(1, 'IF', 'Informatika',      1),
(2, 'SI', 'Sistem Informasi', 1);

INSERT INTO Room (id_room, code, location, capacity) VALUES
(1, 'R101', 'Gedung A Lantai 1', 40),
(2, 'LAB1', 'Gedung B Lantai 1', 30);

-- Semester 1 sudah lewat (nilai sudah ada), semester 2 sedang berjalan
INSERT INTO Semesters (id_semester, academic_year, start_date, end_date, academic_term) VALUES
(1, '2025/2026', '2025-09-01', '2026-01-31', 'Ganjil'),
(2, '2026/2027', '2026-09-01', '2027-01-31', 'Ganjil');

INSERT INTO Lecturers (id_lecturer, code, name, id_program, id_faculty, id_user) VALUES
(1, 'DSN01', 'Dr. Hendra Wijaya, M.Kom.', 1, 1, 2),
(2, 'DSN02', 'Dr. Rina Kartika, M.T.',    2, 1, 3);

INSERT INTO Students (id_student, number, name, gpa, id_program, id_faculty, id_user) VALUES
(1, '2023110001', 'Andi Pratama',   'A',  1, 1, 4),
(2, '2023110002', 'Siti Nurhaliza', 'A-', 2, 1, 5);

INSERT INTO Subjects (id_subject, code, name, credit, id_program, id_faculty) VALUES
(1, 'IF101', 'Algoritma dan Pemrograman',        3, 1, 1),
(2, 'IF102', 'Basis Data',                       3, 1, 1),
(3, 'SI101', 'Sistem Informasi Manajemen',       3, 2, 1),
(4, 'IF201', 'Pemrograman Berorientasi Objek',   3, 1, 1);

-- Jadwal 1-2: semester 1 (selesai). Jadwal 3-4: semester 2 (registrasi dibuka)
INSERT INTO Schedules (id_schedule, code, day, start_hour, end_hour, registration_status, quota,
                       id_subject, id_program, id_faculty, id_lecturer, id_room, id_semester) VALUES
(1, 'JDW001', 'Monday',    8, 10, 'Closed', NULL, 1, 1, 1, 1, 1, 1),
(2, 'JDW002', 'Tuesday',  10, 12, 'Closed', NULL, 2, 1, 1, 1, 2, 1),
(3, 'JDW003', 'Wednesday', 8, 10, 'Open',   30,   4, 1, 1, 1, 1, 2),
(4, 'JDW004', 'Thursday', 10, 12, 'Open',   NULL, 3, 2, 1, 2, 2, 2);

-- Kartu studi (KST), satu per mahasiswa per semester
-- IPS semester 1 Andi = A (dari nilai A dan A-); semester berjalan belum ada IPS
INSERT INTO Student_Cards (id_card, code, char_semester, id_student, id_semester) VALUES
(1, 'KST001', NULL, 2, 2),   -- Siti, semester 2
(2, 'KST002', 'A',  1, 1),   -- Andi, semester 1
(3, 'KST003', NULL, 1, 2);   -- Andi, semester 2

-- Andi: 2 kelas semester 1 (bernilai) + JDW003 (sedang diambil)
-- Siti: JDW003 dan JDW004 (sedang diambil)
-- Andi belum mengambil JDW004, jadi masih muncul di tab Registrasi
-- id_card harus kartu milik mahasiswa itu pada semester yang sama dengan jadwalnya
INSERT INTO Enrollments (id_enrollment, id_student, id_schedule, id_card) VALUES
(1, 1, 1, 2),
(2, 1, 2, 2),
(3, 1, 3, 3),
(4, 2, 3, 1),
(5, 2, 4, 1);

-- Nilai semester 1 (riwayat, untuk transkrip)
INSERT INTO Grades (id_grade, end_grade, char_grade, id_enrollment) VALUES
(1, 90.5, 'A',  1),
(2, 85.0, 'A-', 2);

-- weight = bobot relatif; nilai akhir = SUM(skor x bobot) / SUM(bobot)
INSERT INTO Tasks (id_task, code, name, description, deadline, weight, id_schedule) VALUES
(1, 'TGS001', 'Tugas 1 PBO', 'Membuat kelas dan objek sederhana', '2026-12-20', 1,   3),
(2, 'TGS002', 'Tugas 2 PBO', 'Implementasi pewarisan',           '2027-01-10', 2,   3),
(3, 'TGS003', 'Tugas 1 SIM', 'Analisis sistem informasi',         '2026-12-22', 1.5, 4);

-- Beragam status: sudah dikumpulkan dan dinilai, dikumpulkan belum dinilai, belum dikumpulkan
INSERT INTO Task_Detail (id_taskdetail, id_enrollment, id_task, submitted_at, score) VALUES
(1, 3, 1, '2026-12-01', 90),
(2, 4, 1, '2026-12-02', 80),
(3, 3, 2, NULL,         NULL),
(4, 4, 2, NULL,         NULL),
(5, 5, 3, '2026-12-03', NULL);

-- Admin (akun adm01)
INSERT INTO `admin` (id_admin, code, name, id_user) VALUES
(1, 'ADM01', 'Admin Satu', 1);
