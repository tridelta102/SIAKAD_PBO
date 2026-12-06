/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model;

/**
 *
 * @author ACER
 */
import java.time.LocalDate;

public class Task_Detail {
    private int id_taskdetail;
    private int id_enrollment;
    private int id_task;
    private LocalDate submitted_at;
    private int score;

    public Task_Detail(int id_taskdetail, int id_enrollment, int id_task, LocalDate submitted_at, int score) {
        this.id_taskdetail = id_taskdetail;
        this.id_enrollment = id_enrollment;
        this.id_task = id_task;
        this.submitted_at = submitted_at;
        this.score = score;
    }

    public int getId_taskdetail() {
        return id_taskdetail;
    }

    public int getId_enrollment() {
        return id_enrollment;
    }

    public int getId_task() {
        return id_task;
    }

    public LocalDate getSubmitted_at() {
        return submitted_at;
    }

    public int getScore() {
        return score;
    }
    
}
