/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model.viewrows;

/**
 *
 * @author ACER
 */
public class StudentEnrollmentRow {
    private int id_enrollment;
    private int id_schedule;
    private String schedule_code;
    private String subject_name;
    private String academic_year;
    private String academic_term;

    public StudentEnrollmentRow(
            int id_enrollment,
            int id_schedule,
            String schedule_code,
            String subject_name,
            String academic_year,
            String academic_term) {

        this.id_enrollment = id_enrollment;
        this.id_schedule = id_schedule;
        this.schedule_code = schedule_code;
        this.subject_name = subject_name;
        this.academic_year = academic_year;
        this.academic_term = academic_term;
    }

    public int getId_enrollment() {
        return id_enrollment;
    }

    public int getId_schedule() {
        return id_schedule;
    }

    public String getSchedule_code() {
        return schedule_code;
    }

    public String getSubject_name() {
        return subject_name;
    }

    public String getAcademic_year() {
        return academic_year;
    }

    public String getAcademic_term() {
        return academic_term;
    }

    @Override
    public String toString() {
        return subject_name + " - " + academic_year
                + " " + academic_term;
    }
}
