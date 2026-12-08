package siakad.dao;

import siakad.model.Grades;
import siakad.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {

    private static final String SELECT
            = "SELECT g.id_grade, g.end_grade, g.char_grade, g.id_enrollment "
            + "FROM Grades g ";

    public int add(Grades grade) throws SQLException {
        String sql
                = "INSERT INTO Grades (end_grade, char_grade, id_enrollment) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDouble(1, grade.getEnd_grade());
            ps.setString(2, String.valueOf(grade.getChar_grade()));
            ps.setInt(3, grade.getId_enrollment());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new SQLException("Could not generate id_grade");
            }
        }
    }

    public Grades findByEnrollment(int idEnrollment)
            throws SQLException {

        String sql = SELECT + "WHERE g.id_enrollment = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEnrollment);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    public List<Grades> findByStudent(int idStudent)
            throws SQLException {

        List<Grades> grades = new ArrayList<>();

        String sql = SELECT
                + "JOIN Enrollments e ON g.id_enrollment = e.id_enrollment "
                + "WHERE e.id_student = ? "
                + "ORDER BY g.id_grade";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idStudent);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grades.add(map(rs));
                }
            }
        }

        return grades;
    }

    private Grades map(ResultSet rs) throws SQLException {
        return new Grades(
                rs.getInt("id_grade"),
                rs.getDouble("end_grade"),
                rs.getString("char_grade").charAt(0),
                rs.getInt("id_enrollment")
        );
    }
}
