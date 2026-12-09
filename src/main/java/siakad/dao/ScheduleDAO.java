package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import siakad.db.DatabaseConnection;
import siakad.model.Schedules;
import siakad.model.viewrows.OpenScheduleRow;

public class ScheduleDAO {

    private static final String SELECT
            = "SELECT id_schedule, code, day, start_hour, end_hour, "
            + "registration_status, quota, id_subject, id_program, "
            + "id_faculty, id_lecturer, id_room, id_semester "
            + "FROM Schedules ";

    public int add(Schedules schedules) throws SQLException {

        String sql = "INSERT INTO Schedules "
                + "(code, day, start_hour, end_hour, "
                + "registration_status, quota, id_subject, "
                + "id_program, id_faculty, id_lecturer, "
                + "id_room, id_semester) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, schedules.getCode());
            ps.setString(2, schedules.getDay().name());
            ps.setInt(3, schedules.getStart_hour());
            ps.setInt(4, schedules.getEnd_hour());
            ps.setString(5, schedules.getRegistration_status().name());
            ps.setInt(6, schedules.getQuota());
            ps.setInt(7, schedules.getId_subject());
            ps.setInt(8, schedules.getId_program());
            ps.setInt(9, schedules.getId_faculty());
            ps.setInt(10, schedules.getId_lecturer());
            ps.setInt(11, schedules.getId_room());
            ps.setInt(12, schedules.getId_semester());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Could not generate id_schedule");
                }

                return keys.getInt(1);
            }
        }
    }

    public List<Schedules> load() throws SQLException {

        List<Schedules> result = new ArrayList<>();

        String sql = SELECT + "ORDER BY id_schedule";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(map(rs));
            }
        }

        return result;
    }

    public Schedules findById(int id_schedule) throws SQLException {

        String sql = SELECT + "WHERE id_schedule = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_schedule);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Schedules schedules) throws SQLException {

        String sql = "UPDATE Schedules SET "
                + "code = ?, day = ?, start_hour = ?, end_hour = ?, "
                + "registration_status = ?, quota = ?, "
                + "id_subject = ?, id_program = ?, id_faculty = ?, "
                + "id_lecturer = ?, id_room = ?, id_semester = ? "
                + "WHERE id_schedule = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, schedules.getCode());
            ps.setString(2, schedules.getDay().name());
            ps.setInt(3, schedules.getStart_hour());
            ps.setInt(4, schedules.getEnd_hour());
            ps.setString(5, schedules.getRegistration_status().name());
            ps.setInt(6, schedules.getQuota());
            ps.setInt(7, schedules.getId_subject());
            ps.setInt(8, schedules.getId_program());
            ps.setInt(9, schedules.getId_faculty());
            ps.setInt(10, schedules.getId_lecturer());
            ps.setInt(11, schedules.getId_room());
            ps.setInt(12, schedules.getId_semester());
            ps.setInt(13, schedules.getId_schedule());

            ps.executeUpdate();
        }
    }

    public void delete(int id_schedule) throws SQLException {

        String sql = "DELETE FROM Schedules WHERE id_schedule = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id_schedule);
            ps.executeUpdate();
        }
    }

    private Schedules map(ResultSet rs) throws SQLException {

        return new Schedules(
                rs.getInt("id_schedule"),
                rs.getString("code"),
                Schedules.Day.valueOf(rs.getString("day")),
                rs.getInt("start_hour"),
                rs.getInt("end_hour"),
                Schedules.Registration_Status.valueOf(
                        rs.getString("registration_status")
                ),
                rs.getInt("quota"),
                rs.getInt("id_subject"),
                rs.getInt("id_program"),
                rs.getInt("id_faculty"),
                rs.getInt("id_lecturer"),
                rs.getInt("id_room"),
                rs.getInt("id_semester")
        );
    }
    
    
    public List<OpenScheduleRow> findRowsByLecturer(int idLecturer) 
            throws SQLException {

        List<OpenScheduleRow> result = new ArrayList<>();

        String sql
                = "SELECT "
                + "s.id_schedule, "
                + "s.code AS schedule_code, "
                + "sub.code AS subject_code, "
                + "sub.name AS subject_name, "
                + "sub.credit, "
                + "l.name AS lecturer_name, "
                + "s.day, "
                + "s.start_hour, "
                + "s.end_hour, "
                + "r.code AS room_code, "
                + "s.quota AS seatsLeft, "
                + "s.id_semester, "
                + "sem.academic_year, "
                + "sem.academic_term "
                + "FROM Schedules s "
                + "JOIN Subjects sub ON s.id_subject = sub.id_subject "
                + "JOIN Lecturers l ON s.id_lecturer = l.id_lecturer "
                + "JOIN Room r ON s.id_room = r.id_room "
                + "JOIN Semesters sem ON s.id_semester = sem.id_semester "
                + "WHERE s.id_lecturer = ? "
                + "ORDER BY s.day, s.start_hour";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idLecturer);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new OpenScheduleRow(
                            rs.getInt("id_schedule"),
                            rs.getString("schedule_code"),
                            rs.getString("subject_code"),
                            rs.getString("subject_name"),
                            rs.getInt("credit"),
                            rs.getString("lecturer_name"),
                            rs.getString("day"),
                            rs.getInt("start_hour"),
                            rs.getInt("end_hour"),
                            rs.getString("room_code"),
                            rs.getInt("seatsLeft"),
                            rs.getInt("id_semester"),
                            rs.getString("academic_year"),
                            rs.getString("academic_term")
                    ));
                }
            }
        }

        return result;
    }
    
    public List<OpenScheduleRow> findRowsByLecturerAndSemester(
            int idLecturer, int idSemester) throws SQLException {

        List<OpenScheduleRow> result = new ArrayList<>();

        String sql
                = "SELECT "
                + "s.id_schedule, "
                + "s.code AS schedule_code, "
                + "sub.code AS subject_code, "
                + "sub.name AS subject_name, "
                + "sub.credit, "
                + "l.name AS lecturer_name, "
                + "s.day, "
                + "s.start_hour, "
                + "s.end_hour, "
                + "r.code AS room_code, "
                + "s.quota AS seatsLeft, "
                + "s.id_semester, "
                + "sem.academic_year, "
                + "sem.academic_term "
                + "FROM Schedules s "
                + "JOIN Subjects sub ON s.id_subject = sub.id_subject "
                + "JOIN Lecturers l ON s.id_lecturer = l.id_lecturer "
                + "JOIN Room r ON s.id_room = r.id_room "
                + "JOIN Semesters sem ON s.id_semester = sem.id_semester "
                + "WHERE s.id_lecturer = ? "
                + "AND s.id_semester = ? "
                + "ORDER BY s.day, s.start_hour";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, idLecturer);
                ps.setInt(2, idSemester);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        result.add(new OpenScheduleRow(
                                rs.getInt("id_schedule"),
                                rs.getString("schedule_code"),
                                rs.getString("subject_code"),
                                rs.getString("subject_name"),
                                rs.getInt("credit"),
                                rs.getString("lecturer_name"),
                                rs.getString("day"),
                                rs.getInt("start_hour"),
                                rs.getInt("end_hour"),
                                rs.getString("room_code"),
                                rs.getInt("seatsLeft"),
                                rs.getInt("id_semester"),
                                rs.getString("academic_year"),
                                rs.getString("academic_term")
                        ));
                    }
                }
            }

            return result;
        }
    
    public List<OpenScheduleRow> findOpenRows() throws SQLException {

        List<OpenScheduleRow> result = new ArrayList<>();

        String sql = "SELECT "
                + "s.id_schedule, "
                + "s.code AS schedule_code, "
                + "sub.code AS subject_code, "
                + "sub.name AS subject_name, "
                + "sub.credit, "
                + "l.name AS lecturer_name, "
                + "s.day, "
                + "s.start_hour, "
                + "s.end_hour, "
                + "r.code AS room_code, "
                + "(s.quota - COUNT(e.id_enrollment)) AS seatsLeft, "
                + "s.id_semester, "
                + "sem.academic_year, "
                + "sem.academic_term "
                + "FROM Schedules s "
                + "JOIN Subjects sub ON s.id_subject = sub.id_subject "
                + "JOIN Lecturers l ON s.id_lecturer = l.id_lecturer "
                + "JOIN Room r ON s.id_room = r.id_room "
                + "JOIN Semesters sem ON s.id_semester = sem.id_semester "
                + "LEFT JOIN Enrollments e ON s.id_schedule = e.id_schedule "
                + "WHERE s.registration_status = 'Open' "
                + "GROUP BY s.id_schedule, s.code, sub.code, sub.name, "
                + "sub.credit, l.name, s.day, s.start_hour, "
                + "s.end_hour, r.code, s.quota, s.id_semester, sem.academic_year, sem.academic_term "
                + "HAVING COUNT(e.id_enrollment) < s.quota "
                + "ORDER BY s.day, s.start_hour";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new OpenScheduleRow(
                        rs.getInt("id_schedule"),
                        rs.getString("schedule_code"),
                        rs.getString("subject_code"),
                        rs.getString("subject_name"),
                        rs.getInt("credit"),
                        rs.getString("lecturer_name"),
                        rs.getString("day"),
                        rs.getInt("start_hour"),
                        rs.getInt("end_hour"),
                        rs.getString("room_code"),
                        rs.getInt("seatsLeft"),
                        rs.getInt("id_semester"),
                        rs.getString("academic_year"),
                        rs.getString("academic_term")
                ));
            }
        }

        return result;
    }
    
    
        
}
