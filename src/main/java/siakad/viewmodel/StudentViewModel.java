/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package siakad.viewmodel;

/**
 *
 * @author ACER
 */

import siakad.dao.StudentCardDAO;
import siakad.model.Semesters;
import siakad.model.viewrows.StudentCardRow;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.EnrollmentDAO;
import siakad.dao.ScheduleDAO;
import siakad.dao.TaskDAO;
import siakad.model.Tasks;
import siakad.model.viewrows.OpenScheduleRow;
import siakad.model.viewrows.StudentEnrollmentRow;

public class StudentViewModel {

    private final StudentCardDAO studentCardDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final ScheduleDAO scheduleDAO;
    private final TaskDAO taskDAO;

    private List<StudentEnrollmentRow> studentEnrollments;
    private List<Tasks> studentTasks;
    private List<OpenScheduleRow> openSchedules;
    private List<Semesters> studentSemesters;
    private List<StudentCardRow> studentCardRows;

    public StudentViewModel() {
        studentCardDAO = new StudentCardDAO();
        enrollmentDAO = new EnrollmentDAO();
        scheduleDAO = new ScheduleDAO();
        taskDAO = new TaskDAO();

        studentEnrollments = new ArrayList<>();
        studentTasks = new ArrayList<>();
        openSchedules = new ArrayList<>();
        studentSemesters = new ArrayList<>();
        studentCardRows = new ArrayList<>();
    }
    
    public void loadStudentSemesters(int idStudent) throws SQLException {

        studentSemesters = studentCardDAO.loadStudentSemesters(idStudent);
    }

    public List<Semesters> getStudentSemesters() {
        return studentSemesters;
    }
    
    public void loadStudentCard(int idStudent, int idSemester) throws SQLException {

        studentCardRows = studentCardDAO.findRowsByStudent(idStudent, idSemester);
    }

    public List<StudentCardRow> getStudentCardRows() {
        return studentCardRows;
    }
    
    public int calculateTotalCredit() {
        int total = 0;

        for (StudentCardRow row : studentCardRows) {
            total += row.getCredit();
        }

        return total;
    }

    public double calculateIPS() {
        double totalPoints = 0;
        int totalGradedCredits = 0;

        for (StudentCardRow row : studentCardRows) {
            String grade = row.getChar_grade();

            if (grade == null) {
                continue;
            }

            double gradePoint;

            switch (grade.toUpperCase()) {
                case "A":
                    gradePoint = 4.0;
                    break;
                case "B":
                    gradePoint = 3.0;
                    break;
                case "C":
                    gradePoint = 2.0;
                    break;
                case "D":
                    gradePoint = 1.0;
                    break;
                case "E":
                    gradePoint = 0.0;
                    break;
                default:
                    continue;
            }

            totalPoints += row.getCredit() * gradePoint;
            totalGradedCredits += row.getCredit();
        }

        if (totalGradedCredits == 0) {
            return -1;
        }

        return totalPoints / totalGradedCredits;
    }
    
    public boolean dropClass(int idEnrollment) throws SQLException {
        return enrollmentDAO.deleteIfNoGrade(idEnrollment);
    }
    
    public void loadOpenSchedules() throws SQLException {
        openSchedules = scheduleDAO.findOpenRows();
    }

    public List<OpenScheduleRow> getOpenSchedules() {
        return openSchedules;
    }
    
    public int enrollStudent(int idStudent, int idSchedule) throws SQLException {
        return enrollmentDAO.enrollIfAvailable(idStudent, idSchedule);
    }
    
    public void loadStudentEnrollments(int idStudent) throws SQLException {
        studentEnrollments = enrollmentDAO.findByStudent(idStudent);
    }

    public List<StudentEnrollmentRow> getStudentEnrollments() {
        return studentEnrollments;
    }

    public void loadStudentTasks(int idEnrollment) throws SQLException {
        studentTasks = taskDAO.findByEnrollments(idEnrollment);
    }

    public List<Tasks> getStudentTasks() {
        return studentTasks;
    }

    public void submitTask(int idEnrollment, int idTask) throws SQLException {
        taskDAO.submit(idEnrollment, idTask);
    }
}
