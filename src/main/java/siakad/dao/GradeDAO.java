package siakad.dao;

import siakad.model.Grades;
import siakad.db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import siakad.model.viewrows.StudentTaskRow;

public class GradeDAO {

    private static final String SELECT
            = "SELECT g.id_grade, g.end_grade, g.char_grade, g.id_enrollment "
            + "FROM Grades g ";

    public int add(Grades grade) throws SQLException {
        String sql
                = "INSERT INTO Grades (end_grade, char_grade, id_enrollment) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDouble(1, grade.getEnd_grade());
            ps.setString(2, String.valueOf(grade.getChar_grade()));
            ps.setInt(3, grade.getId_enrollment());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new SQLException("Could not generate id_grade");
            }
        }
    }

    public Grades findByEnrollment(int idEnrollment)
            throws SQLException {

        String sql = SELECT + "WHERE g.id_enrollment = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEnrollment);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }

        return null;
    }

    public List<Grades> findByStudent(int idStudent)
            throws SQLException {

        List<Grades> grades = new ArrayList<>();

        String sql = SELECT
                + "JOIN Enrollments e ON g.id_enrollment = e.id_enrollment "
                + "WHERE e.id_student = ? "
                + "ORDER BY g.id_grade";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idStudent);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    grades.add(map(rs));
                }
            }
        }

        return grades;
    }

    private Grades map(ResultSet rs) throws SQLException {
        return new Grades(
                rs.getInt("id_grade"),
                rs.getDouble("end_grade"),
                rs.getString("char_grade").charAt(0),
                rs.getInt("id_enrollment")
        );
    }
    
    public List<StudentTaskRow> findByTask(int idTask)
            throws SQLException {

        List<StudentTaskRow> students = new ArrayList<>();

        String sql
                = "SELECT td.id_taskdetail, "
                + "e.id_enrollment, "
                + "s.number AS student_number, "
                + "s.name AS student_name, "
                + "t.deadline, "
                + "td.submitted_at, "
                + "td.score "
                + "FROM Task_Detail td "
                + "JOIN Enrollments e "
                + "ON td.id_enrollment = e.id_enrollment "
                + "JOIN Students s "
                + "ON e.id_student = s.id_student "
                + "JOIN Tasks t "
                + "ON td.id_task = t.id_task "
                + "WHERE t.id_task = ? "
                + "ORDER BY s.number";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idTask);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Date deadlineDate = rs.getDate("deadline");
                    Date submittedDate = rs.getDate("submitted_at");

                    LocalDate deadline = deadlineDate != null
                            ? deadlineDate.toLocalDate()
                            : null;

                    LocalDate submittedAt = submittedDate != null
                            ? submittedDate.toLocalDate()
                            : null;

                    StudentTaskRow student = new StudentTaskRow(
                            rs.getInt("id_taskdetail"),
                            rs.getInt("id_enrollment"),
                            rs.getString("student_number"),
                            rs.getString("student_name"),
                            deadline,
                            submittedAt,
                            (Integer) rs.getObject("score")
                    );

                    students.add(student);
                }
            }
        }

        return students;
    }
    
    public void updateTaskScore(int idTaskDetail, int score)
            throws SQLException {

        String sql
                = "UPDATE Task_Detail "
                + "SET score = ? "
                + "WHERE id_taskdetail = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, score);
            ps.setInt(2, idTaskDetail);

            ps.executeUpdate();
        }
    }
    
    public void submitEndGrades(int idSchedule) throws SQLException {

        String selectSQL
                = "SELECT e.id_enrollment, "
                + "SUM(td.score * t.weight) / SUM(t.weight) AS end_grade, "
                + "COUNT(t.id_task) AS total_tasks, "
                + "COUNT(td.score) AS graded_tasks "
                + "FROM Enrollments e "
                + "JOIN Tasks t ON t.id_schedule = e.id_schedule "
                + "LEFT JOIN Task_Detail td "
                + "ON td.id_enrollment = e.id_enrollment "
                + "AND td.id_task = t.id_task "
                + "WHERE e.id_schedule = ? "
                + "GROUP BY e.id_enrollment";

        String insertSQL
                = "INSERT INTO Grades (end_grade, char_grade, id_enrollment) "
                + "VALUES (?, ?, ?)";

        String updateSQL
                = "UPDATE Grades "
                + "SET end_grade = ?, char_grade = ? "
                + "WHERE id_enrollment = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement selectPS = conn.prepareStatement(selectSQL); PreparedStatement insertPS = conn.prepareStatement(insertSQL); PreparedStatement updatePS = conn.prepareStatement(updateSQL)) {

                selectPS.setInt(1, idSchedule);

                try (ResultSet rs = selectPS.executeQuery()) {

                    boolean foundStudent = false;

                    while (rs.next()) {

                        foundStudent = true;

                        int idEnrollment = rs.getInt("id_enrollment");
                        int totalTasks = rs.getInt("total_tasks");
                        int gradedTasks = rs.getInt("graded_tasks");

                        if (totalTasks == 0 || gradedTasks != totalTasks) {
                            throw new SQLException(
                                    "Some students still have ungraded tasks."
                            );
                        }

                        double endGrade = rs.getDouble("end_grade");

                        char charGrade;

                        if (endGrade >= 85) {
                            charGrade = 'A';
                        } else if (endGrade >= 75) {
                            charGrade = 'B';
                        } else if (endGrade >= 55) {
                            charGrade = 'C';
                        } else if (endGrade >= 40) {
                            charGrade = 'D';
                        } else {
                            charGrade = 'E';
                        }

                        String checkSQL
                                = "SELECT id_grade FROM Grades WHERE id_enrollment = ?";

                        try (PreparedStatement checkPS = conn.prepareStatement(checkSQL)) {

                            checkPS.setInt(1, idEnrollment);

                            try (ResultSet checkRS = checkPS.executeQuery()) {

                                if (checkRS.next()) {
                                    updatePS.setDouble(1, endGrade);
                                    updatePS.setString(2, String.valueOf(charGrade));
                                    updatePS.setInt(3, idEnrollment);
                                    updatePS.executeUpdate();

                                } else {
                                    insertPS.setDouble(1, endGrade);
                                    insertPS.setString(2, String.valueOf(charGrade));
                                    insertPS.setInt(3, idEnrollment);
                                    insertPS.executeUpdate();
                                }
                            }
                        }
                    }

                    if (!foundStudent) {
                        throw new SQLException("No students or tasks found.");
                    }
                }

                conn.commit();

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
