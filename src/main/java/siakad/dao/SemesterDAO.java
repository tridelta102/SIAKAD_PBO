package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Semesters;

public class SemesterDAO {

    public boolean add(Semesters semester) {
        String sql = "INSERT INTO Semesters (academic_year, start_date, end_date, academic_term) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semester.getAcademicYear());
            ps.setDate(2, semester.getStartDate());
            ps.setDate(3, semester.getEndDate());
            ps.setString(4, semester.getAcademicTerm());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Semesters> load() throws SQLException {
        List<Semesters> list = new ArrayList<>();
        String sql = "SELECT * FROM Semesters";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Semesters(
                        rs.getInt("id_semester"),
                        rs.getString("academic_year"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
                        rs.getString("academic_term")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Semesters semester) {
        String sql = "UPDATE Semesters SET academic_year = ?, start_date = ?, end_date = ?, academic_term = ? WHERE id_semester = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semester.getAcademicYear());
            ps.setDate(2, semester.getStartDate());
            ps.setDate(3, semester.getEndDate());
            ps.setString(4, semester.getAcademicTerm());
            ps.setInt(5, semester.getId_semester());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int idSemester) {
        String sql = "DELETE FROM Semesters WHERE id_semester = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSemester);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
}
