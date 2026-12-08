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

public class Semesters {

        private int id_semester;
        private String academic_year;
        private LocalDate start_date;
        private LocalDate end_date;
        private Academic_Term academic_term;

        public enum Academic_Term {
            Ganjil,
            Genap,
            Pendek
        }

        public Semesters(
                int id_semester,
                String academic_year,
                LocalDate start_date,
                LocalDate end_date,
                Academic_Term academic_term
        ) {
            this.id_semester = id_semester;
            this.academic_year = academic_year;
            this.start_date = start_date;
            this.end_date = end_date;
            this.academic_term = academic_term;
        }

        public int getId_semester() {
            return id_semester;
        }

        public String getAcademic_year() {
            return academic_year;
        }

        public LocalDate getStart_date() {
            return start_date;
        }

        public LocalDate getEnd_date() {
            return end_date;
        }

        public Academic_Term getAcademic_term() {
            return academic_term;
        }

        @Override
        public String toString() {
            return academic_year + " - " + academic_term;
        }

}
