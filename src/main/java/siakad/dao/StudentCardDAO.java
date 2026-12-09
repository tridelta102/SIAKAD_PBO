package siakad.dao;

import siakad.model.viewrows.StudentCardRow;
import siakad.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.model.Semesters;
import siakad.model.StudentCards;

public class StudentCardDAO {

    private static final String SELECT_ROWS
            = "SELECT "
            + "e.id_enrollment, "
            + "sub.code AS subject_code, "
            + "sub.name AS subject_name, "
            + "sub.credit, "
            + "l.name AS lecturer_name, "
            + "s.day, "
            + "s.start_hour, "
            + "s.end_hour, "
            + "r.code AS room_code, "
            + "sc.id_semester, "
            + "sem.academic_year, "
            + "sem.academic_term, "
            + "s.registration_status, "
            + "g.char_grade "
            + "FROM student_cards sc "
            + "JOIN enrollments e ON sc.id_student = e.id_student "
            + "JOIN schedules s ON e.id_schedule = s.id_schedule "
            + "AND sc.id_semester = s.id_semester "
            + "JOIN subjects sub ON s.id_subject = sub.id_subject "
            + "JOIN lecturers l ON s.id_lecturer = l.id_lecturer "
            + "JOIN room r ON s.id_room = r.id_room "
            + "JOIN semesters sem ON sc.id_semester = sem.id_semester "
            + "LEFT JOIN grades g ON e.id_enrollment = g.id_enrollment ";

    
    public int add(StudentCards card) throws SQLException {
        String sql
                = "INSERT INTO student_cards "
                + "(code, char_semester, id_student, id_semester) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, card.getCode());
            ps.setString(2, String.valueOf(card.getChar_semester()));
            ps.setInt(3, card.getId_student());
            ps.setInt(4, card.getId_semester());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new SQLException("Could not generate id_card");
            }
        }
    }
    
    public List<StudentCardRow> findRowsByStudent( int idStudent, int idSemester ) throws SQLException {

        List<StudentCardRow> rows = new ArrayList<>();

        String sql = SELECT_ROWS
                + "WHERE sc.id_student = ? "
                + "AND sc.id_semester = ? "
                + "ORDER BY sub.code";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idStudent);
            ps.setInt(2, idSemester);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
            }
        }

        return rows;
    }
    
    public List<Semesters> loadStudentSemesters(int idStudent)
            throws SQLException {

        List<Semesters> semesters = new ArrayList<>();

        String sql = "SELECT DISTINCT sem.id_semester, "
                + "sem.academic_year, "
                + "sem.start_date, "
                + "sem.end_date, "
                + "sem.academic_term "
                + "FROM student_cards sc "
                + "JOIN Semesters sem ON sc.id_semester = sem.id_semester "
                + "WHERE sc.id_student = ? "
                + "ORDER BY sem.start_date DESC";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idStudent);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    semesters.add(new Semesters(
                            rs.getInt("id_semester"),
                            rs.getString("academic_year"),
                            rs.getDate("start_date"),
                            rs.getDate("end_date"),
                            rs.getString("academic_term")
                    ));
                }
            }
        }

        return semesters;
    }

    private StudentCardRow mapRow(ResultSet rs) throws SQLException {
        return new StudentCardRow(
                rs.getInt("id_enrollment"),
                rs.getString("subject_code"),
                rs.getString("subject_name"),
                rs.getInt("credit"),
                rs.getString("lecturer_name"),
                rs.getString("day"),
                rs.getInt("start_hour"),
                rs.getInt("end_hour"),
                rs.getString("room_code"),
                rs.getInt("id_semester"),
                rs.getString("academic_year"),
                rs.getString("academic_term"),
                rs.getString("registration_status"),
                rs.getString("char_grade")
        );
    }
}
