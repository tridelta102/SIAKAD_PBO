package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.admin;

public class AdminDAO {

    private static final String SELECT = "SELECT a.id_admin, a.code, a.name, "
            + "a.id_user, u.password_hash FROM `admin` a "
            + "JOIN Users u ON u.id_user = a.id_user ";

    public int add(admin administrator) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUser = UserDAO.insertUser(
                        conn, administrator.getIdentifier(), administrator.getPassword(), "admin");

                String sql = "INSERT INTO `admin` (code, name, id_user) VALUES (?, ?, ?)";
                int idAdmin;
                try (PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, administrator.getCode());
                    ps.setString(2, administrator.getName());
                    ps.setInt(3, idUser);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not generate id_admin");
                        }
                        idAdmin = keys.getInt(1);
                    }
                }
                conn.commit();
                return idAdmin;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<admin> load() throws SQLException {
        List<admin> result = new ArrayList<>();
        String sql = SELECT + "ORDER BY a.id_admin";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    public admin findById(int id_admin) throws SQLException {
        String sql = SELECT + "WHERE a.id_admin = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_admin);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(admin administrator) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "UPDATE `admin` SET code = ?, name = ? WHERE id_admin = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, administrator.getCode());
                    ps.setString(2, administrator.getName());
                    ps.setInt(3, administrator.getId_admin());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Users SET username = ? WHERE id_user = ?")) {
                    ps.setString(1, administrator.getIdentifier());
                    ps.setInt(2, administrator.getId_user());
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

    public void delete(int id_admin) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUser;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_user FROM `admin` WHERE id_admin = ?")) {
                    ps.setInt(1, id_admin);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.commit();
                            return;
                        }
                        idUser = rs.getInt("id_user");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM `admin` WHERE id_admin = ?")) {
                    ps.setInt(1, id_admin);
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

    private admin map(ResultSet rs) throws SQLException {
        return new admin(
                rs.getInt("id_admin"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getInt("id_user"),
                rs.getString("password_hash")
        );
    }
}
