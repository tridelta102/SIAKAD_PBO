/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model;

/**
 *
 * @author ACER
 */
public class Enrollments {
    private int id_enrollment;
    private int id_student;
    private int id_schedule;
    private int id_card;

    public Enrollments(int id_enrollment, int id_student, int id_schedule, int id_card) {
        this.id_enrollment = id_enrollment;
        this.id_student = id_student;
        this.id_schedule = id_schedule;
        this.id_card = id_card;
    }

    public int getId_enrollment() {
        return id_enrollment;
    }

    public int getId_student() {
        return id_student;
    }

    public int getId_schedule() {
        return id_schedule;
    }

    public int getId_card() {
        return id_card;
    }
    
    
}
