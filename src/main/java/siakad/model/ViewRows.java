/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model;

/**
 *
 * @author ACER
 */
import java.time.LocalDate;

public final class ViewRows {

    private ViewRows() {
    }

    // Tab KRS (mahasiswa): satu baris = satu enrollment
    public record KrsRow(
            int idEnrollment,
            String subjectCode,
            String subjectName,
            int credit,
            String lecturerName,
            String day,
            int startHour,
            int endHour,
            String roomCode,
            int idSemester,
            String academicYear,
            String academicTerm,
            String registrationStatus, // 'Open' / 'Closed', untuk tombol Batal Kelas
            String charGrade // null = belum dinilai, ditampilkan "-" oleh ViewModel
    ) {}

    // Tab Registrasi (mahasiswa): satu baris = satu jadwal yang terbuka
    public record OpenScheduleRow(
            int idSchedule,
            String scheduleCode,
            String subjectCode,
            String subjectName,
            int credit,
            String lecturerName,
            String day,
            int startHour,
            int endHour,
            String roomCode,
            int seatsLeft // COALESCE(quota, capacity) dikurangi jumlah enrollment
    ) {}

    // Tab Tugas (mahasiswa): satu baris = satu tugas milik mahasiswa
    public record StudentTaskRow(
            int idTaskDetail,
            String taskCode,
            String taskName,
            String description,
            String subjectName,
            LocalDate deadline,
            LocalDate submittedAt, // null = belum mengumpulkan
            Integer score // null = belum dinilai
    ) {}

    // Tab Tugas (dosen): satu baris = satu mahasiswa pada satu tugas
    public record TaskStatusRow(
            int idTaskDetail,
            String studentNumber,
            String studentName,
            LocalDate deadline, // untuk menandai terlambat
            LocalDate submittedAt, // null = belum mengumpulkan
            Integer score // null = belum dinilai
    ) {}
}
