/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Tasks;

public class TaskDAO {
    private static final String SELECT = "SELECT t.id_task, t.code, t.name, "
            + "t.description, t.deadline, t.weight, t.id_schedule "
            + "FROM Tasks t ";
    
    public int add(Tasks tasks) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = "INSERT INTO Tasks "
                        + "(code, name, description, deadline, weight, id_schedule) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                int idTask;
                
                try(PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, tasks.getCode());
                    ps.setString(2, tasks.getName());
                    ps.setString(3, tasks.getDescription());
                    ps.setDate(4, java.sql.Date.valueOf(tasks.getDeadline()));
                    ps.setDouble(5, tasks.getWeight());
                    ps.setInt(6, tasks.getId_schedule());
                
                    ps.executeUpdate();
                    
                    try (ResultSet keys = ps.getGeneratedKeys()){
                        if(!keys.next()){
                            throw new SQLException("Could no generate id_task");
                        }
                        idTask = keys.getInt(1);
                    }
                }
                
                createTaskDetails(conn, idTask, tasks.getId_schedule());
                
                    conn.commit();
                    return idTask;
                } catch (SQLException e){
                    conn.rollback();
                    throw e;
                } finally {
                    conn.setAutoCommit(true);
                }
            }
        }
    
        public List<Tasks> load() throws SQLException {
            List<Tasks> result = new ArrayList<>();
            String sql = SELECT + "ORDER BY t.id_task";
            try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    result.add(map(rs));
                }
            }
            return result;
        }
        
        public Tasks findById(int id_task) throws SQLException {
            String sql = SELECT + "WHERE t.id_task = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id_task);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs) : null;
                }
            }
        }
        
        public void update(Tasks tasks) throws SQLException{
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    String sql = "UPDATE Tasks SET code = ?, name = ?, "
                            + "description = ?, deadline = ?, weight = ?, id_schedule = ? "
                            + "WHERE id_task = ?";
                    
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, tasks.getCode());
                        ps.setString(2, tasks.getName());
                        ps.setString(3, tasks.getDescription());
                        ps.setDate(4, java.sql.Date.valueOf(tasks.getDeadline()));
                        ps.setDouble(5, tasks.getWeight());
                        ps.setInt(6, tasks.getId_schedule());
                        ps.setInt(7, tasks.getId_task());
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
        
        public void delete(int id_task) throws SQLException {
            try (Connection conn = DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "DELETE FROM Tasks WHERE id_task = ?")) {
                        ps.setInt(1, id_task);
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
        
        private Tasks map(ResultSet rs) throws SQLException {
            return new Tasks(
                    rs.getInt("id_task"),
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDate("deadline").toLocalDate(),
                    rs.getDouble("weight"),
                    rs.getInt("id_schedule")
            );
        }
    
        
        public List<Tasks> findByEnrollments(int id_enrollment) throws SQLException{
            List<Tasks> result = new ArrayList<>();

            String sql = "SELECT t.id_task, t.code, t.name, "
                    + "t.description, t.deadline, t.weight, "
                    + "t.id_schedule "
                    + "FROM Tasks t "
                    + "JOIN task_detail td ON td.id_task = t.id_task "
                    + "WHERE td.id_enrollment = ? "
                    + "ORDER BY t.deadline";

            try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, id_enrollment);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                }
            return result;
            }
        }
            
    public void submit(int idEnrollment, int idTask)
            throws SQLException {

        String sql = "UPDATE task_detail "
                + "SET submitted_at = CURRENT_TIMESTAMP "
                + "WHERE id_enrollment = ? AND id_task = ? "
                + "AND submitted_at IS NULL";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEnrollment);
            ps.setInt(2, idTask);

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException(
                        "Task not found or already submitted"
                );
            }
        }
    }
    
    public List<Tasks> findBySchedule(int idSchedule) throws SQLException {
        List<Tasks> result = new ArrayList<>();

        String sql = SELECT
                + "WHERE t.id_schedule = ? "
                + "ORDER BY t.deadline";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSchedule);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }

        return result;
    }
    
    private void createTaskDetails(
            Connection conn,
            int idTask,
            int idSchedule) throws SQLException {

        String sql
                = "INSERT INTO task_detail (id_enrollment, id_task) "
                + "SELECT id_enrollment, ? "
                + "FROM Enrollments "
                + "WHERE id_schedule = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTask);
            ps.setInt(2, idSchedule);

            ps.executeUpdate();
        }
    }
        
}
