/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model.viewrows;

import java.time.LocalDate;

/**
 *
 * @author ACER
 */
public class StudentTaskRow {
        private int id_task_detail;
        private String student_number;
        private String student_name;
        private LocalDate deadline;
        private LocalDate submitted_at;
        private Integer score;
        private int id_enrollment;

    public StudentTaskRow(
            int id_task_detail,
            int id_enrollment,
            String student_number,
            String student_name,
            LocalDate deadline,
            LocalDate submitted_at,
            Integer score) {
        this.id_task_detail = id_task_detail;
        this.id_enrollment = id_enrollment;
        this.student_number = student_number;
        this.student_name = student_name;
        this.deadline = deadline;
        this.submitted_at = submitted_at;
        this.score = score;
    }

    public int getId_task_detail() {
        return id_task_detail;
    }

    public String getStudent_number() {
        return student_number;
    }

    public String getStudent_name() {
        return student_name;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public LocalDate getSubmitted_at() {
        return submitted_at;
    }

    public Integer getScore() {
        return score;
    }
    
    public int getId_enrollment() {
        return id_enrollment;
    }
    
}
