/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model;

/**
 *
 * @author ACER
 */
public class Room {
    private int id_room;
    private String code;
    private String location;
    private int capacity;

    public Room(int id_room, String code, String location, int capacity) {
        this.id_room = id_room;
        this.code = code;
        this.location = location;
        this.capacity = capacity;
    }

    public int getIdRoom() {
        return id_room;
    }

    public String getCode() {
        return code;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }
    
    @Override
    public String toString() {
        return code;   // dipakai combobox (misalnya di form Jadwal)
    }
}
