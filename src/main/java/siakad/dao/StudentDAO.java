package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Students;

public class StudentDAO {

    private static final String SELECT = "SELECT s.id_student, s.number, s.name, s.gpa, "
            + "s.id_program, s.id_faculty, s.id_user, u.password_hash "
            + "FROM Students s JOIN Users u ON u.id_user = s.id_user ";

    public int add(Students student) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUser = UserDAO.insertUser(
                        conn, student.getIdentifier(), student.getPassword(), "student");

                String sql = "INSERT INTO Students "
                        + "(number, name, gpa, id_program, id_faculty, id_user) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                int idStudent;
                try (PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, student.getNumber());
                    ps.setString(2, student.getName());
                    ps.setString(3, student.getGpa());
                    ps.setInt(4, student.getId_program());
                    ps.setInt(5, student.getId_faculty());
                    ps.setInt(6, idUser);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not generate id_student");
                        }
                        idStudent = keys.getInt(1);
                    }
                }
                conn.commit();
                return idStudent;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Students> load() throws SQLException {
        List<Students> result = new ArrayList<>();
        String sql = SELECT + "ORDER BY s.id_student";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public Students findById(int id_student) throws SQLException {
        String sql = SELECT + "WHERE s.id_student = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_student);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Students student) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE Students SET number = ?, name = ?, gpa = ?, "
                        + "id_program = ?, id_faculty = ? WHERE id_student = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, student.getNumber());
                    ps.setString(2, student.getName());
                    ps.setString(3, student.getGpa());
                    ps.setInt(4, student.getId_program());
                    ps.setInt(5, student.getId_faculty());
                    ps.setInt(6, student.getId_student());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Users SET username = ? WHERE id_user = ?")) {
                    ps.setString(1, student.getIdentifier());
                    ps.setInt(2, student.getId_user());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void delete(int id_student) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUser;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_user FROM Students WHERE id_student = ?")) {
                    ps.setInt(1, id_student);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.commit();
                            return;
                        }
                        idUser = rs.getInt("id_user");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM Students WHERE id_student = ?")) {
                    ps.setInt(1, id_student);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM Users WHERE id_user = ?")) {
                    ps.setInt(1, idUser);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Students map(ResultSet rs) throws SQLException {
        return new Students(
                rs.getInt("id_student"),
                rs.getString("number"),
                rs.getString("name"),
                rs.getString("gpa"),
                rs.getInt("id_program"),
                rs.getInt("id_faculty"),
                rs.getInt("id_user"),
                rs.getString("password_hash")
        );
    }
    
    public void updateGPA(int idStudent, String gpa) throws SQLException {
        String sql = "UPDATE Students SET gpa = ? WHERE id_student = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, gpa);
            ps.setInt(2, idStudent);
            ps.executeUpdate();
        }
    }
    
    public boolean recalculateGpa(int idStudent) {
        String avgSql = "SELECT AVG(g.end_grade) AS avg_grade "
                + "FROM Grades g "
                + "JOIN Enrollments e ON g.id_enrollment = e.id_enrollment "
                + "WHERE e.id_student = ? AND g.end_grade IS NOT NULL";
        String updateSql = "UPDATE Students SET gpa = ? WHERE id_student = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            String letter = null;

            try (PreparedStatement ps = conn.prepareStatement(avgSql)) {
                ps.setInt(1, idStudent);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        double avg = rs.getDouble("avg_grade");
                        if (!rs.wasNull()) {
                            letter = toLetter(avg);
                        }
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, letter);
                ps.setInt(2, idStudent);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        
    }
    
    public void recalculateGpaBySchedule(int idSchedule) {
        String sql = "SELECT id_student FROM Enrollments WHERE id_schedule = ?";
        List<Integer> studentIds = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSchedule);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    studentIds.add(rs.getInt("id_student"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        for (int idStudent : studentIds) {
            recalculateGpa(idStudent);
        }
    }
    
    private String toLetter(double score) {
        if (score >= 85) {
            return "A";
        }
        if (score >= 75) {
            return "B";
        }
        if (score >= 55) {
            return "C";
        }
        if (score >= 40) {
            return "D";
        }
        return "E";
    }
}
