package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Faculty;

public class FacultyDAO {

    public boolean add(Faculty faculty) {
        String sql = "INSERT INTO Faculty (code, name) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, faculty.getCode());
            ps.setString(2, faculty.getName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Faculty> load() {
        List<Faculty> list = new ArrayList<>();
        String sql = "SELECT * FROM Faculty";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Faculty(
                        rs.getInt("id_faculty"),
                        rs.getString("code"),
                        rs.getString("name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Faculty faculty) {
        String sql = "UPDATE Faculty SET code = ?, name = ? WHERE id_faculty = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, faculty.getCode());
            ps.setString(2, faculty.getName());
            ps.setInt(3, faculty.getIdFaculty());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int idFaculty) {
        String sql = "DELETE FROM Faculty WHERE id_faculty = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFaculty);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
