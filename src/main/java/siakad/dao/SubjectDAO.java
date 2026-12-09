package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Subjects;

public class SubjectDAO {

    public boolean add(Subjects subject) {
        String sql = "INSERT INTO Subjects (code, name, credit, id_program, id_faculty) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getCode());
            ps.setString(2, subject.getName());
            ps.setInt(3, subject.getCredit());
            ps.setInt(4, subject.getIdProgram());
            ps.setInt(5, subject.getIdFaculty());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Subjects> load() {
        List<Subjects> list = new ArrayList<>();
        String sql = "SELECT * FROM Subjects";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Subjects(
                        rs.getInt("id_subject"),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("credit"),
                        rs.getInt("id_program"),
                        rs.getInt("id_faculty")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Subjects subject) {
        String sql = "UPDATE Subjects SET code = ?, name = ?, credit = ?, id_program = ?, id_faculty = ? WHERE id_subject = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getCode());
            ps.setString(2, subject.getName());
            ps.setInt(3, subject.getCredit());
            ps.setInt(4, subject.getIdProgram());
            ps.setInt(5, subject.getIdFaculty());
            ps.setInt(6, subject.getIdSubject());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int idSubject) {
        String sql = "DELETE FROM Subjects WHERE id_subject = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSubject);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
