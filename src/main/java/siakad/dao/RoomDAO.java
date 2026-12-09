package siakad.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Room;

public class RoomDAO {

    public boolean add(Room room) {
        String sql = "INSERT INTO Room (code, location, capacity) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getCode());
            ps.setString(2, room.getLocation());
            ps.setInt(3, room.getCapacity());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Room> load() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM Room";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Room(
                        rs.getInt("id_room"),
                        rs.getString("code"),
                        rs.getString("location"),
                        rs.getInt("capacity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean update(Room room) {
        String sql = "UPDATE Room SET code = ?, location = ?, capacity = ? WHERE id_room = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, room.getCode());
            ps.setString(2, room.getLocation());
            ps.setInt(3, room.getCapacity());
            ps.setInt(4, room.getIdRoom());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int idRoom) {
        String sql = "DELETE FROM Room WHERE id_room = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idRoom);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
