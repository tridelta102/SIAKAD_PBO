package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Lecturers;

public class LecturerDAO {

    private static final String SELECT = "SELECT l.id_lecturer, l.code, l.name, "
            + "l.id_program, l.id_faculty, l.id_user, u.password_hash "
            + "FROM Lecturers l JOIN Users u ON u.id_user = l.id_user ";

    public int add(Lecturers lecturer) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUser = UserDAO.insertUser(
                        conn, lecturer.getIdentifier(), lecturer.getPassword(), "lecturer");

                String sql = "INSERT INTO Lecturers "
                        + "(code, name, id_program, id_faculty, id_user) "
                        + "VALUES (?, ?, ?, ?, ?)";
                int idLecturer;
                try (PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, lecturer.getCode());
                    ps.setString(2, lecturer.getName());
                    ps.setInt(3, lecturer.getId_program());
                    ps.setInt(4, lecturer.getId_faculty());
                    ps.setInt(5, idUser);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not generate id_lecturer");
                        }
                        idLecturer = keys.getInt(1);
                    }
                }
                conn.commit();
                return idLecturer;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Lecturers> load() throws SQLException {
        List<Lecturers> result = new ArrayList<>();
        String sql = SELECT + "ORDER BY l.id_lecturer";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public Lecturers findById(int id_lecturer) throws SQLException {
        String sql = SELECT + "WHERE l.id_lecturer = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_lecturer);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Lecturers lecturer) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE Lecturers SET code = ?, name = ?, "
                        + "id_program = ?, id_faculty = ? WHERE id_lecturer = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, lecturer.getCode());
                    ps.setString(2, lecturer.getName());
                    ps.setInt(3, lecturer.getId_program());
                    ps.setInt(4, lecturer.getId_faculty());
                    ps.setInt(5, lecturer.getId_lecturer());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Users SET username = ? WHERE id_user = ?")) {
                    ps.setString(1, lecturer.getIdentifier());
                    ps.setInt(2, lecturer.getId_user());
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

    public void delete(int id_lecturer) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUser;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_user FROM Lecturers WHERE id_lecturer = ?")) {
                    ps.setInt(1, id_lecturer);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.commit();
                            return;
                        }
                        idUser = rs.getInt("id_user");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM Lecturers WHERE id_lecturer = ?")) {
                    ps.setInt(1, id_lecturer);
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

    private Lecturers map(ResultSet rs) throws SQLException {
        return new Lecturers(
                rs.getInt("id_lecturer"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getInt("id_program"),
                rs.getInt("id_faculty"),
                rs.getInt("id_user"),
                rs.getString("password_hash")
        );
    }
}
