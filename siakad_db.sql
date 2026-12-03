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
-- Enrollments
-- -----------------------------------------------------
CREATE TABLE Enrollments (
  id_enrollment INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_student    INT UNSIGNED NOT NULL,
  id_schedule   INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_enrollment),
  UNIQUE KEY Enrollments_student_schedule_UN (id_student, id_schedule),
  CONSTRAINT Enrollments_Students_FK
    FOREIGN KEY (id_student) REFERENCES Students (id_student),
  CONSTRAINT Enrollments_Schedules_FK
    FOREIGN KEY (id_schedule) REFERENCES Schedules (id_schedule)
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
-- Student_Cards (1 kartu per mahasiswa per semester)
-- char_semester = IPS dalam huruf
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
-- Tasks
-- -----------------------------------------------------
CREATE TABLE Tasks (
  id_task     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  code        VARCHAR(10)  NOT NULL,
  name        VARCHAR(100) NULL,
  description VARCHAR(500) NULL,
  deadline    DATE NULL,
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
