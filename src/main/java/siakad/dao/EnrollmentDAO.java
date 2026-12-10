package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import siakad.db.DatabaseConnection;
import siakad.model.viewrows.StudentEnrollmentRow;

public class EnrollmentDAO {
    
    public static final int ENROLL_SUCCESS = 1;
    public static final int ENROLL_DUPLICATE = 0;
    public static final int ENROLL_FULL = -1;
    public static final int ENROLL_CLOSED = -2;
    public static final int ENROLL_NOT_FOUND = -3;
    int idSemester;
    
    
    public int enroll(int idStudent, int idSchedule)
            throws SQLException {

        String sql = "INSERT INTO Enrollments "
                + "(id_student, id_schedule) "
                + "VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idStudent);
            ps.setInt(2, idSchedule);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException(
                            "Could not generate id_enrollment"
                    );
                }

                return keys.getInt(1);
            }
        }
    }

    public boolean isEnrolled(int idStudent, int idSchedule)
            throws SQLException {

        String sql = "SELECT 1 FROM Enrollments "
                + "WHERE id_student = ? AND id_schedule = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idStudent);
            ps.setInt(2, idSchedule);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    public int enrollIfAvailable(int idStudent, int idSchedule)
            throws SQLException {

        String checkSchedule = "SELECT quota, registration_status, id_semester "
                + "FROM Schedules "
                + "WHERE id_schedule = ? FOR UPDATE";

        String checkDuplicate = "SELECT 1 FROM Enrollments "
                + "WHERE id_student = ? AND id_schedule = ?";

        String countEnrollment = "SELECT COUNT(*) "
                + "FROM Enrollments WHERE id_schedule = ?";

        String insert = "INSERT INTO Enrollments "
                + "(id_student, id_schedule, id_card) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int quota;
                String status;

                // Lock jadwal selama proses pendaftaran.
                try (PreparedStatement ps = conn.prepareStatement(checkSchedule)) {
                    ps.setInt(1, idSchedule);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return ENROLL_NOT_FOUND;
                        }

                        quota = rs.getInt("quota");
                        status = rs.getString("registration_status");
                        idSemester = rs.getInt("id_semester");
                    }
                }

                if (!"Open".equals(status)) {
                    conn.rollback();
                    return ENROLL_CLOSED;
                }

                // Periksa apakah mahasiswa sudah terdaftar.
                try (PreparedStatement ps = conn.prepareStatement(checkDuplicate)) {
                    ps.setInt(1, idStudent);
                    ps.setInt(2, idSchedule);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return ENROLL_DUPLICATE;
                        }
                    }
                }

                // Hitung jumlah mahasiswa yang sudah terdaftar.
                int enrolledCount;

                try (PreparedStatement ps = conn.prepareStatement(countEnrollment)) {
                    ps.setInt(1, idSchedule);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        enrolledCount = rs.getInt(1);
                    }
                }

                if (enrolledCount >= quota) {
                    conn.rollback();
                    return ENROLL_FULL;
                }

                String createCard = "INSERT INTO Student_Cards "
                        + "(id_student, id_semester) "
                        + "VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "id_card = LAST_INSERT_ID(id_card)";

                try (PreparedStatement ps = conn.prepareStatement(createCard)) {
                    ps.setInt(1, idStudent);
                    ps.setInt(2, idSemester);
                    ps.executeUpdate();
                }

                int idCard;

                String findCard = "SELECT id_card FROM Student_Cards "
                        + "WHERE id_student = ? AND id_semester = ?";

                try (PreparedStatement ps = conn.prepareStatement(findCard)) {
                    ps.setInt(1, idStudent);
                    ps.setInt(2, idSemester);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Failed to retrieve Student Card");
                        }

                        idCard = rs.getInt("id_card");
                    }
                }
                int idEnrollment;

                try (PreparedStatement ps = conn.prepareStatement(
                        insert, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, idStudent);
                    ps.setInt(2, idSchedule);
                    ps.setInt(3, idCard);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not generate id_enrollment");
                        }

                        idEnrollment = keys.getInt(1);
                    }
                }
                
                String createTaskDetails
                        = "INSERT INTO task_detail (id_enrollment, id_task) "
                        + "SELECT ?, t.id_task "
                        + "FROM Tasks t "
                        + "WHERE t.id_schedule = ? "
                        + "AND NOT EXISTS ("
                        + "    SELECT 1 FROM task_detail td "
                        + "    WHERE td.id_enrollment = ? "
                        + "    AND td.id_task = t.id_task"
                        + ")";

                try (PreparedStatement ps = conn.prepareStatement(createTaskDetails)) {
                    ps.setInt(1, idEnrollment);
                    ps.setInt(2, idSchedule);
                    ps.setInt(3, idEnrollment);

                    ps.executeUpdate();
                }
                conn.commit();
                return ENROLL_SUCCESS;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
    
    public boolean deleteIfNoGrade(int idEnrollment) throws SQLException {
        String sql = "DELETE FROM Enrollments "
                + "WHERE id_enrollment = ? "
                + "AND NOT EXISTS ("
                + "    SELECT 1 FROM Grades "
                + "    WHERE Grades.id_enrollment = Enrollments.id_enrollment"
                + ")";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEnrollment);

            return ps.executeUpdate() > 0;
        }
    }
    
    public List<StudentEnrollmentRow> findByStudent(int idStudent)
            throws SQLException {

        List<StudentEnrollmentRow> result = new ArrayList<>();

        String sql = "SELECT "
                + "e.id_enrollment, "
                + "s.id_schedule, "
                + "s.code AS schedule_code, "
                + "sub.name AS subject_name, "
                + "sem.academic_year, "
                + "sem.academic_term "
                + "FROM Enrollments e "
                + "JOIN Schedules s ON e.id_schedule = s.id_schedule "
                + "JOIN Subjects sub ON s.id_subject = sub.id_subject "
                + "JOIN Semesters sem ON s.id_semester = sem.id_semester "
                + "WHERE e.id_student = ? "
                + "ORDER BY sem.start_date DESC, sub.name";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idStudent);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new StudentEnrollmentRow(
                            rs.getInt("id_enrollment"),
                            rs.getInt("id_schedule"),
                            rs.getString("schedule_code"),
                            rs.getString("subject_name"),
                            rs.getString("academic_year"),
                            rs.getString("academic_term")
                    ));
                }
            }
        }

        return result;
    }
}
