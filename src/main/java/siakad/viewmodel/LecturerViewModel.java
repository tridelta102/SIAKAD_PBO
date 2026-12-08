package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import siakad.dao.ScheduleDAO;
import siakad.model.Lecturers;
import siakad.model.viewrows.OpenScheduleRow;
import siakad.dao.TaskDAO;
import siakad.model.Tasks;

public class LecturerViewModel {

    private final Lecturers lecturer;
    private final ScheduleDAO scheduleDAO;
    private final TaskDAO taskDAO;
    private List<Tasks> tasks;

    private List<OpenScheduleRow> schedules;

        public LecturerViewModel(Lecturers lecturer) {
            this.lecturer = lecturer;
            this.scheduleDAO = new ScheduleDAO();
            this.taskDAO = new TaskDAO();
            
            this.schedules = new ArrayList<>();
            this.tasks = new ArrayList<>();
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
    
}
