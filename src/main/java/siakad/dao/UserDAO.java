package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import siakad.db.DatabaseConnection;
import siakad.model.Lecturers;
import siakad.model.Students;
import siakad.model.Users;
import siakad.model.admin;

public class UserDAO {

    public Users findByUsername(String username) throws SQLException {
        String sql = "SELECT id_user, password_hash, role FROM Users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int idUser = rs.getInt("id_user");
                String passwordHash = rs.getString("password_hash");
                String role = rs.getString("role");

                switch (role.toLowerCase()) {
                    case "student":
                        return findStudent(conn, idUser, passwordHash);
                    case "lecturer":
                        return findLecturer(conn, idUser, passwordHash);
                    case "admin":
                        return findAdmin(conn, idUser, passwordHash);
                    default:
                        return null;
                }
            }
        }
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM Users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void updatePassword(int id_user, String password_hash) throws SQLException {
        String sql = "UPDATE Users SET password_hash = ? WHERE id_user = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, password_hash);
            ps.setInt(2, id_user);
            ps.executeUpdate();
        }
    }

    static int insertUser(Connection conn, String username,
            String password_hash, String role) throws SQLException {
        String sql = "INSERT INTO Users (username, password_hash, role) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, password_hash);
            ps.setString(3, role);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Could not generate id_user");
                }
                return keys.getInt(1);
            }
        }
    }

    private Students findStudent(Connection conn, int idUser, String passwordHash)
            throws SQLException {
        String sql = "SELECT id_student, number, name, gpa, id_program, id_faculty "
                + "FROM Students WHERE id_user = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Students(
                        rs.getInt("id_student"),
                        rs.getString("number"),
                        rs.getString("name"),
                        rs.getString("gpa"),
                        rs.getInt("id_program"),
                        rs.getInt("id_faculty"),
                        idUser,
                        passwordHash
                );
            }
        }
    }

    private Lecturers findLecturer(Connection conn, int idUser, String passwordHash)
            throws SQLException {
        String sql = "SELECT id_lecturer, code, name, id_program, id_faculty "
                + "FROM Lecturers WHERE id_user = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Lecturers(
                        rs.getInt("id_lecturer"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("id_program"),
                        rs.getInt("id_faculty"),
                        idUser,
                        passwordHash
                );
            }
        }
    }

    private admin findAdmin(Connection conn, int idUser, String passwordHash)
            throws SQLException {
        String sql = "SELECT id_admin, code, name FROM `admin` WHERE id_user = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new admin(
                        rs.getInt("id_admin"),
                        rs.getString("code"),
                        rs.getString("name"),
                        idUser,
                        passwordHash
                );
            }
        }
    }
}
