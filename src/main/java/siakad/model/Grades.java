/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model;

/**
 *
 * @author ACER
 */
public class Grades {
    private int id_grade;
    private double end_grade;
    private char char_grade;
    private int id_enrollment;

    public Grades(int id_grade, double end_grade, char char_grade, int id_enrollment) {
        this.id_grade = id_grade;
        this.end_grade = end_grade;
        this.char_grade = char_grade;
        this.id_enrollment = id_enrollment;
    }

    public int getId_grade() {
        return id_grade;
    }

    public double getEnd_grade() {
        return end_grade;
    }

    public char getChar_grade() {
        return char_grade;
    }

    public int getId_enrollment() {
        return id_enrollment;
    }
    
    
}
