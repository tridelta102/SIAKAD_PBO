/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model;

/**
 *
 * @author ACER
 */

public class Schedules {
    private int id_schedule;
    private String code;
    private Day day;
    private int start_hour;
    private int end_hour;
    private Registration_Status registration_status;
    private int quota;
    private int id_subject;
    private int id_program;
    private int id_faculty;
    private int id_lecturer;
    private int id_room;
    private int id_semester;

    public static enum Day {
        Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday
    }

    public static enum Registration_Status {
        Open, Closed
    }
    
    public Schedules(
                int id_schedule, 
                String code, 
                Day day, 
                int start_hour, 
                int end_hour, 
                Registration_Status registration_status, 
                int quota, 
                int id_subject, 
                int id_program, 
                int id_faculty, 
                int id_lecturer, 
                int id_room, 
                int id_semester
            ) {
        this.id_schedule = id_schedule;
        this.code = code;
        this.day = day;
        this.start_hour = start_hour;
        this.end_hour = end_hour;
        this.registration_status = registration_status;
        this.quota = quota;
        this.id_subject = id_subject;
        this.id_program = id_program;
        this.id_faculty = id_faculty;
        this.id_lecturer = id_lecturer;
        this.id_room = id_room;
        this.id_semester = id_semester;
    }

    public int getId_schedule() {
        return id_schedule;
    }

    public String getCode() {
        return code;
    }

    public Day getDay() {
        return day;
    }

    public int getStart_hour() {
        return start_hour;
    }

    public int getEnd_hour() {
        return end_hour;
    }

    public Registration_Status getRegistration_status() {
        return registration_status;
    }

    public int getQuota() {
        return quota;
    }

    public int getId_subject() {
        return id_subject;
    }

    public int getId_program() {
        return id_program;
    }

    public int getId_faculty() {
        return id_faculty;
    }

    public int getId_lecturer() {
        return id_lecturer;
    }

    public int getId_room() {
        return id_room;
    }

    public int getId_semester() {
        return id_semester;
    }
    
    @Override
    public String toString() {
        return code + "-" + " - " + day + " ("
                + start_hour + ":00 - " + end_hour + ":00)";
    }
    
}
