package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import siakad.db.DatabaseConnection;

public class EnrollmentDAO {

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
}
