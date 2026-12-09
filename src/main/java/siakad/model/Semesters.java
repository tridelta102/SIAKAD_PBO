package siakad.model;

import java.sql.Date;

public class Semesters {
    private int idSemester;
    private String academicYear;
    private Date startDate;
    private Date endDate;
    private String academicTerm;

    public Semesters(int idSemester, String academicYear, Date startDate, Date endDate, String academicTerm) {
        this.idSemester = idSemester;
        this.academicYear = academicYear;
        this.startDate = startDate;
        this.endDate = endDate;
        this.academicTerm = academicTerm;
    }

    public Semesters(String academicYear, Date startDate, Date endDate, String academicTerm) {
        this.academicYear = academicYear;
        this.startDate = startDate;
        this.endDate = endDate;
        this.academicTerm = academicTerm;
    }

    public int getId_semester() {
        return idSemester;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public String getAcademicTerm() {
        return academicTerm;
    }
    
    @Override
    public String toString() {
        return academicYear + " - " + academicTerm;
    }
}
