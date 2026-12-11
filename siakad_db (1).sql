-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Dec 11, 2026 at 04:01 AM
-- Server version: 8.4.7
-- PHP Version: 8.3.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `siakad_db`
--

-- --------------------------------------------------------

CREATE DATABASE IF NOT EXISTS siakad_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE siakad_db;

--
-- Table structure for table `admin`
--

DROP TABLE IF EXISTS `admin`;
CREATE TABLE IF NOT EXISTS `admin` (
  `id_admin` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_user` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_admin`),
  UNIQUE KEY `admin_code_UN` (`code`),
  UNIQUE KEY `admin_Users_UN` (`id_user`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `admin`
--

INSERT INTO `admin` (`id_admin`, `code`, `name`, `id_user`) VALUES
(1, 'ADM01', 'Admin Satu', 1);

-- --------------------------------------------------------

--
-- Table structure for table `enrollments`
--

DROP TABLE IF EXISTS `enrollments`;
CREATE TABLE IF NOT EXISTS `enrollments` (
  `id_enrollment` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `id_student` int UNSIGNED NOT NULL,
  `id_schedule` int UNSIGNED NOT NULL,
  `id_card` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_enrollment`),
  UNIQUE KEY `Enrollments_student_schedule_UN` (`id_student`,`id_schedule`),
  KEY `Enrollments_Schedules_FK` (`id_schedule`),
  KEY `Enrollments_Student_Cards_FK` (`id_card`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `enrollments`
--

INSERT INTO `enrollments` (`id_enrollment`, `id_student`, `id_schedule`, `id_card`) VALUES
(3, 1, 1, 2),
(4, 3, 2, 3),
(5, 1, 3, 2);

-- --------------------------------------------------------

--
-- Table structure for table `faculty`
--

DROP TABLE IF EXISTS `faculty`;
CREATE TABLE IF NOT EXISTS `faculty` (
  `id_faculty` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_faculty`),
  UNIQUE KEY `Faculty_code_UN` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `faculty`
--

INSERT INTO `faculty` (`id_faculty`, `code`, `name`) VALUES
(1, 'FTI', 'Fakultas Teknologi Informasi'),
(2, 'FTEK', 'Fakultas Elektronika Komputer');

-- --------------------------------------------------------

--
-- Table structure for table `grades`
--

DROP TABLE IF EXISTS `grades`;
CREATE TABLE IF NOT EXISTS `grades` (
  `id_grade` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `end_grade` double DEFAULT NULL,
  `char_grade` char(2) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_enrollment` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_grade`),
  UNIQUE KEY `Grades_Enrollments_UN` (`id_enrollment`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `grades`
--

INSERT INTO `grades` (`id_grade`, `end_grade`, `char_grade`, `id_enrollment`) VALUES
(1, 87.5, 'A', 3),
(2, 90, 'A', 5);

-- --------------------------------------------------------

--
-- Table structure for table `lecturers`
--

DROP TABLE IF EXISTS `lecturers`;
CREATE TABLE IF NOT EXISTS `lecturers` (
  `id_lecturer` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_program` int UNSIGNED NOT NULL,
  `id_faculty` int UNSIGNED NOT NULL,
  `id_user` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_lecturer`),
  UNIQUE KEY `Lecturers_code_UN` (`code`),
  UNIQUE KEY `Lecturers_Users_UN` (`id_user`),
  KEY `Lecturers_Programs_FK` (`id_program`,`id_faculty`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `lecturers`
--

INSERT INTO `lecturers` (`id_lecturer`, `code`, `name`, `id_program`, `id_faculty`, `id_user`) VALUES
(1, 'DSN01', 'Dr. Hendra Wijaya, M.Kom.', 1, 1, 2),
(2, 'DSN02', 'Dr. Rina Kartika, M.T.', 2, 1, 3);

-- --------------------------------------------------------

--
-- Table structure for table `programs`
--

DROP TABLE IF EXISTS `programs`;
CREATE TABLE IF NOT EXISTS `programs` (
  `id_program` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `id_faculty` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_program`,`id_faculty`),
  UNIQUE KEY `Programs_code_UN` (`code`),
  KEY `Programs_Faculty_FK` (`id_faculty`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `programs`
--

INSERT INTO `programs` (`id_program`, `code`, `name`, `id_faculty`) VALUES
(1, 'TI', 'Informatika', 1),
(2, 'SI', 'Sistem Informasi', 1),
(3, 'TK', 'Teknik Komputer', 2);

-- --------------------------------------------------------

--
-- Table structure for table `room`
--

DROP TABLE IF EXISTS `room`;
CREATE TABLE IF NOT EXISTS `room` (
  `id_room` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `location` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `capacity` int UNSIGNED DEFAULT NULL,
  PRIMARY KEY (`id_room`),
  UNIQUE KEY `Room_code_UN` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `room`
--

INSERT INTO `room` (`id_room`, `code`, `location`, `capacity`) VALUES
(1, 'R101', 'Gedung A Lantai 1', 40);

-- --------------------------------------------------------

--
-- Table structure for table `schedules`
--

DROP TABLE IF EXISTS `schedules`;
CREATE TABLE IF NOT EXISTS `schedules` (
  `id_schedule` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `day` enum('Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday') COLLATE utf8mb4_unicode_ci NOT NULL,
  `start_hour` int NOT NULL,
  `end_hour` int NOT NULL,
  `registration_status` enum('Open','Closed') COLLATE utf8mb4_unicode_ci NOT NULL,
  `quota` int UNSIGNED DEFAULT NULL,
  `id_subject` int UNSIGNED NOT NULL,
  `id_program` int UNSIGNED NOT NULL,
  `id_faculty` int UNSIGNED NOT NULL,
  `id_lecturer` int UNSIGNED NOT NULL,
  `id_room` int UNSIGNED NOT NULL,
  `id_semester` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_schedule`),
  UNIQUE KEY `Schedules_code_UN` (`code`),
  KEY `Schedules_Subjects_FK` (`id_subject`,`id_program`,`id_faculty`),
  KEY `Schedules_Lecturers_FK` (`id_lecturer`),
  KEY `Schedules_Room_FK` (`id_room`),
  KEY `Schedules_Semesters_FK` (`id_semester`)
) ;

--
-- Dumping data for table `schedules`
--

INSERT INTO `schedules` (`id_schedule`, `code`, `day`, `start_hour`, `end_hour`, `registration_status`, `quota`, `id_subject`, `id_program`, `id_faculty`, `id_lecturer`, `id_room`, `id_semester`) VALUES
(1, 'JD001', 'Monday', 8, 10, 'Open', 2, 1, 1, 1, 1, 1, 1),
(2, 'JD002', 'Tuesday', 9, 11, 'Open', 2, 2, 2, 1, 2, 1, 1),
(3, 'JD003', 'Friday', 16, 18, 'Open', 2, 3, 1, 1, 1, 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `semesters`
--

DROP TABLE IF EXISTS `semesters`;
CREATE TABLE IF NOT EXISTS `semesters` (
  `id_semester` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `academic_year` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `academic_term` enum('Ganjil','Genap','Pendek') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_semester`),
  UNIQUE KEY `Semesters_year_term_UN` (`academic_year`,`academic_term`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `semesters`
--

INSERT INTO `semesters` (`id_semester`, `academic_year`, `start_date`, `end_date`, `academic_term`) VALUES
(1, '2026/2027', '2026-09-01', '2027-01-31', 'Ganjil'),
(2, '2027/2028', '2027-01-12', '2027-07-12', 'Genap');

-- --------------------------------------------------------

--
-- Table structure for table `students`
--

DROP TABLE IF EXISTS `students`;
CREATE TABLE IF NOT EXISTS `students` (
  `id_student` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `number` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `gpa` char(2) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_program` int UNSIGNED NOT NULL,
  `id_faculty` int UNSIGNED NOT NULL,
  `id_user` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_student`),
  UNIQUE KEY `Students_number_UN` (`number`),
  UNIQUE KEY `Students_Users_UN` (`id_user`),
  KEY `Students_Programs_FK` (`id_program`,`id_faculty`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `students`
--

INSERT INTO `students` (`id_student`, `number`, `name`, `gpa`, `id_program`, `id_faculty`, `id_user`) VALUES
(1, '672027001', 'Andi Pratama', 'A', 1, 1, 4),
(2, '672027002', 'Siti Nurhaliza', NULL, 1, 1, 5),
(3, '672027003', 'Budi Santoso', NULL, 2, 1, 6);

-- --------------------------------------------------------

--
-- Table structure for table `student_cards`
--

DROP TABLE IF EXISTS `student_cards`;
CREATE TABLE IF NOT EXISTS `student_cards` (
  `id_card` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `char_semester` char(2) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_student` int UNSIGNED NOT NULL,
  `id_semester` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_card`),
  UNIQUE KEY `Student_Cards_semester_student_UN` (`id_semester`,`id_student`),
  KEY `Student_Cards_Students_FK` (`id_student`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `student_cards`
--

INSERT INTO `student_cards` (`id_card`, `code`, `char_semester`, `id_student`, `id_semester`) VALUES
(2, NULL, NULL, 1, 1),
(3, NULL, NULL, 3, 1);

-- --------------------------------------------------------

--
-- Table structure for table `subjects`
--

DROP TABLE IF EXISTS `subjects`;
CREATE TABLE IF NOT EXISTS `subjects` (
  `id_subject` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `credit` tinyint UNSIGNED DEFAULT NULL,
  `id_program` int UNSIGNED NOT NULL,
  `id_faculty` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_subject`,`id_program`,`id_faculty`),
  UNIQUE KEY `Subjects_code_UN` (`code`),
  KEY `Subjects_Programs_FK` (`id_program`,`id_faculty`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `subjects`
--

INSERT INTO `subjects` (`id_subject`, `code`, `name`, `credit`, `id_program`, `id_faculty`) VALUES
(1, 'TI101', 'Pemrograman Berorientasi Objek', 3, 1, 1),
(2, 'SI101', 'Basis Data', 3, 2, 1),
(3, 'TI102', 'UI/UX', 3, 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `tasks`
--

DROP TABLE IF EXISTS `tasks`;
CREATE TABLE IF NOT EXISTS `tasks` (
  `id_task` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `deadline` date DEFAULT NULL,
  `weight` double UNSIGNED NOT NULL DEFAULT '1',
  `id_schedule` int UNSIGNED NOT NULL,
  PRIMARY KEY (`id_task`),
  UNIQUE KEY `Tasks_code_UN` (`code`),
  KEY `Tasks_Schedules_FK` (`id_schedule`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tasks`
--

INSERT INTO `tasks` (`id_task`, `code`, `name`, `description`, `deadline`, `weight`, `id_schedule`) VALUES
(1, 'T001', 'Tugas 1', 'Tugas!', '2026-12-12', 2, 1),
(2, 'T002', 'Tugas 2', 'Tugas!', '2026-12-13', 2, 1),
(3, 'BD001', 'Tugas 1', 'Tugas!', '2026-12-12', 12, 2),
(4, 'UI001', 'Tugas 1', 'Buka Figma', '2026-12-13', 1, 3),
(6, 'UI002', 'Tugas 2', 'Buka FIgma 2', '2026-12-14', 1, 3);

-- --------------------------------------------------------

--
-- Table structure for table `task_detail`
--

DROP TABLE IF EXISTS `task_detail`;
CREATE TABLE IF NOT EXISTS `task_detail` (
  `id_taskdetail` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `id_enrollment` int UNSIGNED NOT NULL,
  `id_task` int UNSIGNED NOT NULL,
  `submitted_at` date DEFAULT NULL,
  `score` int DEFAULT NULL,
  PRIMARY KEY (`id_taskdetail`),
  UNIQUE KEY `Task_Detail_enrollment_task_UN` (`id_enrollment`,`id_task`),
  KEY `Task_Detail_Tasks_FK` (`id_task`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `task_detail`
--

INSERT INTO `task_detail` (`id_taskdetail`, `id_enrollment`, `id_task`, `submitted_at`, `score`) VALUES
(1, 3, 1, '2026-12-11', 80),
(2, 3, 2, '2026-12-11', 100),
(4, 4, 3, NULL, NULL),
(5, 5, 4, '2026-12-11', 95),
(6, 5, 6, '2026-12-11', 85);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE IF NOT EXISTS `users` (
  `id_user` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` enum('admin','lecturer','student') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id_user`),
  UNIQUE KEY `Users_username_UN` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id_user`, `username`, `password_hash`, `role`) VALUES
(1, 'ADM01', '$2a$12$LkVnX9NQACDYNrqItkA9T.XJTqOJPQTHLLOV08S0G.NONTPB/D4Pu', 'admin'),
(2, 'DSN01', '$2a$12$RwB09/Mw8H92l1eO0PgVDOJVjS9z8bkDQJA2ByAf5ByN/BgD8Y8UG', 'lecturer'),
(3, 'DSN02', '$2a$12$A91ppZ9mSYbompjG3Gwc3.tCM2JOx8VYMFl9vxH4yDxSMHSYFalei', 'lecturer'),
(4, '672027001', '$2a$12$2LYRIkpKZxPEGeG6FEOT.e5kPY4b4ljXGMu7rVwD24jPYJCP0HIny', 'student'),
(5, '672027002', '$2a$12$BMfObF9e6koBiSRmHua0Depcu6fZLgHnR33lwbhNAokYuwlobR9LG', 'student'),
(6, '672027003', '$2a$12$7SSZuHQqvM8R6b.51.D0BeFrfDng3aEUHvI6xQgIfnkzRLHlWvCZC', 'student');

--
-- Constraints for dumped tables
--

--
-- Constraints for table `admin`
--
ALTER TABLE `admin`
  ADD CONSTRAINT `admin_Users_FK` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`);

--
-- Constraints for table `enrollments`
--
ALTER TABLE `enrollments`
  ADD CONSTRAINT `Enrollments_Schedules_FK` FOREIGN KEY (`id_schedule`) REFERENCES `schedules` (`id_schedule`),
  ADD CONSTRAINT `Enrollments_Student_Cards_FK` FOREIGN KEY (`id_card`) REFERENCES `student_cards` (`id_card`),
  ADD CONSTRAINT `Enrollments_Students_FK` FOREIGN KEY (`id_student`) REFERENCES `students` (`id_student`);

--
-- Constraints for table `grades`
--
ALTER TABLE `grades`
  ADD CONSTRAINT `Grades_Enrollments_FK` FOREIGN KEY (`id_enrollment`) REFERENCES `enrollments` (`id_enrollment`);

--
-- Constraints for table `lecturers`
--
ALTER TABLE `lecturers`
  ADD CONSTRAINT `Lecturers_Programs_FK` FOREIGN KEY (`id_program`,`id_faculty`) REFERENCES `programs` (`id_program`, `id_faculty`),
  ADD CONSTRAINT `Lecturers_Users_FK` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`);

--
-- Constraints for table `programs`
--
ALTER TABLE `programs`
  ADD CONSTRAINT `Programs_Faculty_FK` FOREIGN KEY (`id_faculty`) REFERENCES `faculty` (`id_faculty`);

--
-- Constraints for table `schedules`
--
ALTER TABLE `schedules`
  ADD CONSTRAINT `Schedules_Lecturers_FK` FOREIGN KEY (`id_lecturer`) REFERENCES `lecturers` (`id_lecturer`),
  ADD CONSTRAINT `Schedules_Room_FK` FOREIGN KEY (`id_room`) REFERENCES `room` (`id_room`),
  ADD CONSTRAINT `Schedules_Semesters_FK` FOREIGN KEY (`id_semester`) REFERENCES `semesters` (`id_semester`),
  ADD CONSTRAINT `Schedules_Subjects_FK` FOREIGN KEY (`id_subject`,`id_program`,`id_faculty`) REFERENCES `subjects` (`id_subject`, `id_program`, `id_faculty`);

--
-- Constraints for table `students`
--
ALTER TABLE `students`
  ADD CONSTRAINT `Students_Programs_FK` FOREIGN KEY (`id_program`,`id_faculty`) REFERENCES `programs` (`id_program`, `id_faculty`),
  ADD CONSTRAINT `Students_Users_FK` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`);

--
-- Constraints for table `student_cards`
--
ALTER TABLE `student_cards`
  ADD CONSTRAINT `Student_Cards_Semesters_FK` FOREIGN KEY (`id_semester`) REFERENCES `semesters` (`id_semester`),
  ADD CONSTRAINT `Student_Cards_Students_FK` FOREIGN KEY (`id_student`) REFERENCES `students` (`id_student`);

--
-- Constraints for table `subjects`
--
ALTER TABLE `subjects`
  ADD CONSTRAINT `Subjects_Programs_FK` FOREIGN KEY (`id_program`,`id_faculty`) REFERENCES `programs` (`id_program`, `id_faculty`);

--
-- Constraints for table `tasks`
--
ALTER TABLE `tasks`
  ADD CONSTRAINT `Tasks_Schedules_FK` FOREIGN KEY (`id_schedule`) REFERENCES `schedules` (`id_schedule`);

--
-- Constraints for table `task_detail`
--
ALTER TABLE `task_detail`
  ADD CONSTRAINT `Task_Detail_Enrollments_FK` FOREIGN KEY (`id_enrollment`) REFERENCES `enrollments` (`id_enrollment`),
  ADD CONSTRAINT `Task_Detail_Tasks_FK` FOREIGN KEY (`id_task`) REFERENCES `tasks` (`id_task`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
