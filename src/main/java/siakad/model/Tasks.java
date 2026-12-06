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

public class Tasks {
    private int id_task;
    private String code;
    private String name;
    private String description;
    private LocalDate deadline;
    private double weight;
    private int id_schedule;

    public Tasks(int id_task, String code, String name, String description, LocalDate deadline, double weight, int id_schedule) {
        this.id_task = id_task;
        this.code = code;
        this.name = name;
        this.description = description;
        this.deadline = deadline;
        this.weight = weight;
        this.id_schedule = id_schedule;
    }

    public int getId_task() {
        return id_task;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public double getWeight(){
        return weight;
    }
    
    public int getId_schedule() {
        return id_schedule;
    }
    
    
}
