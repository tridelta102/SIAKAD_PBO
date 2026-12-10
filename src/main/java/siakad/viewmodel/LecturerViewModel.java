package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import siakad.dao.ScheduleDAO;
import siakad.model.Lecturers;
import siakad.model.viewrows.OpenScheduleRow;
import siakad.dao.TaskDAO;
import siakad.model.Tasks;
import siakad.dao.GradeDAO;
import siakad.dao.StudentDAO;
import siakad.model.viewrows.StudentTaskRow;

public class LecturerViewModel {

    private final Lecturers lecturer;
    private final ScheduleDAO scheduleDAO;
    private final TaskDAO taskDAO;
    private List<Tasks> tasks;

    private List<OpenScheduleRow> schedules;
    
    private final GradeDAO gradeDAO;
    private List<StudentTaskRow> studentTaskRows;
    
    private final StudentDAO studentDAO;

        public LecturerViewModel(Lecturers lecturer) {
            this.lecturer = lecturer;
            this.scheduleDAO = new ScheduleDAO();
            this.taskDAO = new TaskDAO();
            this.studentDAO = new StudentDAO();
            
            this.schedules = new ArrayList<>();
            this.tasks = new ArrayList<>();
            gradeDAO = new GradeDAO();
            studentTaskRows = new ArrayList<>();
        }

        public void loadAllSchedules() throws SQLException {
            schedules = scheduleDAO.findRowsByLecturer(lecturer.getId_lecturer());
        }
        
        public void loadSchedulesByPeriod(int idSemester)
            throws SQLException {

            int idLecturer = lecturer.getId_lecturer();

            schedules = scheduleDAO.findRowsByLecturerAndSemester(
                idLecturer,
                idSemester
            );
        }

        public List<OpenScheduleRow> getSchedules() {
            return schedules;
        }
        
        public void loadTasksBySchedule(int idSchedule)
                throws SQLException {

            tasks = taskDAO.findBySchedule(idSchedule);
        }

        public List<Tasks> getTasks() {
            return tasks;
        }
        
        public void loadStudentsByTask(int idTask) throws SQLException {
        studentTaskRows = gradeDAO.findByTask(idTask);
        }

        public List<StudentTaskRow> getStudentTaskRows() {
            return studentTaskRows;
        }

        public void updateTaskScore(int idTaskDetail, int score)
                throws SQLException {
            gradeDAO.updateTaskScore(idTaskDetail, score);
        }
        
        public void submitEndGrades(int idSchedule) throws SQLException {
            gradeDAO.submitEndGrades(idSchedule);
            studentDAO.recalculateGpaBySchedule(idSchedule);
        }
    
}
