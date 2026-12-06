/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model;

/**
 *
 * @author ACER
 */
public class StudentCards {
    private int id_card;
    private String code;
    private char char_semester;
    private int id_student;
    private int id_semester;

    public StudentCards(int id_card, String code, char char_semester, int id_student, int id_semester) {
        this.id_card = id_card;
        this.code = code;
        this.char_semester = char_semester;
        this.id_student = id_student;
        this.id_semester = id_semester;
    }

    public int getId_card() {
        return id_card;
    }

    public String getCode() {
        return code;
    }

    public char getChar_semester() {
        return char_semester;
    }

    public int getId_student() {
        return id_student;
    }

    public int getId_semester() {
        return id_semester;
    }
    
}
