package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Programs;

public class ProgramDAO {

    public boolean add(Programs program) {
        String sql = "INSERT INTO Programs (code, name, id_faculty) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, program.getCode());
            ps.setString(2, program.getName());
            ps.setInt(3, program.getIdFaculty());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Programs> load() {
        List<Programs> list = new ArrayList<>();
        String sql = "SELECT * FROM Programs";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Programs(
                        rs.getInt("id_program"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("id_faculty")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Programs program) {
        String sql = "UPDATE Programs SET code = ?, name = ?, id_faculty = ? WHERE id_program = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, program.getCode());
            ps.setString(2, program.getName());
            ps.setInt(3, program.getIdFaculty());
            ps.setInt(4, program.getIdProgram());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int idProgram) {
        String sql = "DELETE FROM Programs WHERE id_program = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProgram);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Programs> loadByFaculty(int idFaculty) {
        List<Programs> list = new ArrayList<>();
        String sql = "SELECT * FROM Programs WHERE id_faculty = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFaculty);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Programs(
                            rs.getInt("id_program"),
                            rs.getString("code"),
                            rs.getString("name"),
                            rs.getInt("id_faculty")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
