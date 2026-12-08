package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import siakad.db.DatabaseConnection;
import siakad.model.Semesters;

public class SemesterDAO {

    
    
    
    public List<Semesters> load() throws SQLException {

        List<Semesters> semesters = new ArrayList<>();

        String sql = "SELECT id_semester, academic_year, "
                + "start_date, end_date, academic_term "
                + "FROM Semesters "
                + "ORDER BY academic_year DESC, id_semester DESC";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Semesters semester = new Semesters(
                        rs.getInt("id_semester"),
                        rs.getString("academic_year"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate(),
                        Semesters.Academic_Term.valueOf(
                                rs.getString("academic_term")
                        )
                );

                semesters.add(semester);
            }
        }

        return semesters;
    }
}
