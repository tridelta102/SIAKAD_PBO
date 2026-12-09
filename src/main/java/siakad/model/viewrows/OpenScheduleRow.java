/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.model.viewrows;

/**
 *
 * @author ACER
 */
public class OpenScheduleRow {
            private int id_schedule;
            private String schedule_code;
            private String subject_code;
            private String subject_name;
            private int credit;
            private String lecturer_name;
            private String day;
            private int start_hour;
            private int end_hour;
            private String room_code;
            private int seatsLeft; // COALESCE(quota, capacity) dikurangi jumlah enrollment
            private int id_semester;
            private String academic_year;
            private String academic_term;

    public OpenScheduleRow(int id_schedule, 
            String schedule_code, 
            String subject_code, 
            String subject_name, 
            int credit, 
            String lecturer_name, 
            String day, 
            int start_hour, 
            int end_hour, 
            String room_code, 
            int seatsLeft, 
            int id_semester, 
            String academic_year, 
            String academic_term) {
        this.id_schedule = id_schedule;
        this.schedule_code = schedule_code;
        this.subject_code = subject_code;
        this.subject_name = subject_name;
        this.credit = credit;
        this.lecturer_name = lecturer_name;
        this.day = day;
        this.start_hour = start_hour;
        this.end_hour = end_hour;
        this.room_code = room_code;
        this.seatsLeft = seatsLeft;
        this.id_semester = id_semester;
        this.academic_year = academic_year;
        this.academic_term = academic_term;
    }

    public int getId_schedule() {
        return id_schedule;
    }

    public String getSchedule_code() {
        return schedule_code;
    }

    public String getSubject_code() {
        return subject_code;
    }

    public String getSubject_name() {
        return subject_name;
    }

    public int getCredit() {
        return credit;
    }

    public String getLecturer_name() {
        return lecturer_name;
    }

    public String getDay() {
        return day;
    }

    public int getStart_hour() {
        return start_hour;
    }

    public int getEnd_hour() {
        return end_hour;
    }

    public String getRoom_code() {
        return room_code;
    }

    public int getSeatsLeft() {
        return seatsLeft;
    }
    
    public int getId_semester() {
        return id_semester;
    }

    public String getAcademic_year() {
        return academic_year;
    }

    public String getAcademic_term() {
        return academic_term;
    }

    @Override
    public String toString() {
        return schedule_code + " - " + subject_name
                + " (" + day + ", "
                + start_hour + ":00-" + end_hour + ":00)";
    }
}
