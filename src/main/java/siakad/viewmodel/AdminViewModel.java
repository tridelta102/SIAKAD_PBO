package siakad.viewmodel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.auth.PasswordUtil;
import siakad.auth.Session;
import siakad.dao.AdminDAO;
import siakad.dao.FacultyDAO;
import siakad.dao.LecturerDAO;
import siakad.dao.ProgramDAO;
import siakad.dao.RoomDAO;
import siakad.dao.ScheduleDAO;
import siakad.dao.SemesterDAO;
import siakad.dao.StudentDAO;
import siakad.dao.SubjectDAO;
import siakad.dao.UserDAO;
import siakad.db.DatabaseConnection;
import siakad.model.Faculty;
import siakad.model.Lecturers;
import siakad.model.Programs;
import siakad.model.Room;
import siakad.model.Schedules;
import siakad.model.Semesters;
import siakad.model.Students;
import siakad.model.Subjects;
import siakad.model.Users;
import siakad.model.admin;

public class AdminViewModel {

    public static class FacultyOption {
        private final int idFaculty;
        private final String code;
        private final String name;

        public FacultyOption(int idFaculty, String code, String name) {
            this.idFaculty = idFaculty;
            this.code = code;
            this.name = name;
        }

        public int getIdFaculty() {
            return idFaculty;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return code + " - " + name;
        }
    }

    public static class ProgramOption {
        private final int idProgram;
        private final int idFaculty;
        private final String code;
        private final String name;

        public ProgramOption(int idProgram, int idFaculty, String code, String name) {
            this.idProgram = idProgram;
            this.idFaculty = idFaculty;
            this.code = code;
            this.name = name;
        }

        public int getIdProgram() {
            return idProgram;
        }

        public int getIdFaculty() {
            return idFaculty;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return code + " - " + name;
        }
    }

    private final StudentDAO studentDAO;
    private final LecturerDAO lecturerDAO;
    private final AdminDAO adminDAO;
    private final UserDAO userDAO;
    private final SubjectDAO subjectDAO;
    private final RoomDAO roomDAO;
    private final SemesterDAO semesterDAO;
    private final ScheduleDAO scheduleDAO;
    private final FacultyDAO facultyDAO = new FacultyDAO();
    private final ProgramDAO programDAO = new ProgramDAO();

    private List<Students> students;
    private List<Lecturers> lecturers;
    private List<admin> admins;
    private List<FacultyOption> faculties;
    private List<ProgramOption> programs;

    public AdminViewModel() {
        this.studentDAO = new StudentDAO();
        this.lecturerDAO = new LecturerDAO();
        this.adminDAO = new AdminDAO();
        this.userDAO = new UserDAO();
        this.subjectDAO = new SubjectDAO();
        this.roomDAO = new RoomDAO();
        this.semesterDAO = new SemesterDAO();
        this.scheduleDAO = new ScheduleDAO();
        
        this.students = new ArrayList<>();
        this.lecturers = new ArrayList<>();
        this.admins = new ArrayList<>();
        this.faculties = new ArrayList<>();
        this.programs = new ArrayList<>();
    }

    public List<FacultyOption> loadFaculties() throws SQLException {
        List<FacultyOption> list = new ArrayList<>();
        String sql = "SELECT id_faculty, code, name FROM Faculty ORDER BY id_faculty";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new FacultyOption(
                        rs.getInt("id_faculty"),
                        rs.getString("code"),
                        rs.getString("name")
                ));
            }
        }
        this.faculties = list;
        return faculties;
    }

    public List<ProgramOption> loadPrograms() throws SQLException {
        List<ProgramOption> list = new ArrayList<>();
        String sql = "SELECT id_program, id_faculty, code, name FROM Programs ORDER BY id_program";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ProgramOption(
                        rs.getInt("id_program"),
                        rs.getInt("id_faculty"),
                        rs.getString("code"),
                        rs.getString("name")
                ));
            }
        }
        this.programs = list;
        return programs;
    }

    public List<FacultyOption> getFaculties() {
        return faculties;
    }

    public List<ProgramOption> getPrograms() {
        return programs;
    }

    public List<ProgramOption> getProgramsByFaculty(int idFaculty) {
        List<ProgramOption> filtered = new ArrayList<>();
        for (ProgramOption p : programs) {
            if (p.getIdFaculty() == idFaculty) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    public String getFacultyLabel(int idFaculty) {
        for (FacultyOption f : faculties) {
            if (f.getIdFaculty() == idFaculty) {
                return f.toString();
            }
        }
        return String.valueOf(idFaculty);
    }

    public String getProgramLabel(int idProgram) {
        for (ProgramOption p : programs) {
            if (p.getIdProgram() == idProgram) {
                return p.toString();
            }
        }
        return String.valueOf(idProgram);
    }

    public List<Students> loadStudents() throws SQLException {
        this.students = studentDAO.load();
        return students;
    }

    public List<Students> getStudents() {
        return students;
    }

    public int addStudent(String number, String name, String gpa,
            int idProgram, int idFaculty, String rawPassword) throws SQLException {
        validateRequired(number, "Student Number (NIM)");
        validateRequired(name, "Student Name");
        validateRequired(rawPassword, "Password");

        String cleanNumber = number.trim();
        if (userDAO.existsByUsername(cleanNumber)) {
            throw new IllegalArgumentException("Username / NIM '" + cleanNumber + "' is already in use.");
        }

        String hash = PasswordUtil.hash(rawPassword);
        String cleanGpa = (gpa == null || gpa.isBlank()) ? null : gpa.trim();
        Students student = new Students(cleanNumber, name.trim(), cleanGpa, idProgram, idFaculty, hash);
        return studentDAO.add(student);
    }

    public void updateStudent(int idStudent, int idUser, String number, String name,
            String gpa, int idProgram, int idFaculty, String newRawPassword) throws SQLException {
        validateRequired(number, "Student Number (NIM)");
        validateRequired(name, "Student Name");

        String cleanGpa = (gpa == null || gpa.isBlank()) ? null : gpa.trim();
        Students updated = new Students(
                idStudent, number.trim(), name.trim(), cleanGpa,
                idProgram, idFaculty, idUser, ""
        );
        studentDAO.update(updated);

        if (newRawPassword != null && !newRawPassword.isBlank()) {
            updateUserPassword(idUser, newRawPassword);
        }
    }

    public void deleteStudent(int idStudent) throws SQLException {
        studentDAO.delete(idStudent);
    }

    // ==================== LECTURERS CRUD ====================

    public List<Lecturers> loadLecturers() throws SQLException {
        this.lecturers = lecturerDAO.load();
        return lecturers;
    }

    public List<Lecturers> getLecturers() {
        return lecturers;
    }

    public int addLecturer(String code, String name,
            int idProgram, int idFaculty, String rawPassword) throws SQLException {
        validateRequired(code, "Lecturer Code");
        validateRequired(name, "Lecturer Name");
        validateRequired(rawPassword, "Password");

        String cleanCode = code.trim();
        if (userDAO.existsByUsername(cleanCode)) {
            throw new IllegalArgumentException("Username / Code '" + cleanCode + "' is already in use.");
        }

        String hash = PasswordUtil.hash(rawPassword);
        Lecturers lecturer = new Lecturers(cleanCode, name.trim(), idProgram, idFaculty, hash);
        return lecturerDAO.add(lecturer);
    }

    public void updateLecturer(int idLecturer, int idUser, String code, String name,
            int idProgram, int idFaculty, String newRawPassword) throws SQLException {
        validateRequired(code, "Lecturer Code");
        validateRequired(name, "Lecturer Name");

        Lecturers updated = new Lecturers(
                idLecturer, code.trim(), name.trim(),
                idProgram, idFaculty, idUser, ""
        );
        lecturerDAO.update(updated);

        if (newRawPassword != null && !newRawPassword.isBlank()) {
            updateUserPassword(idUser, newRawPassword);
        }
    }

    public void deleteLecturer(int idLecturer) throws SQLException {
        lecturerDAO.delete(idLecturer);
    }

    public List<admin> loadAdmins() throws SQLException {
        this.admins = adminDAO.load();
        return admins;
    }

    public List<admin> getAdmins() {
        return admins;
    }

    public int addAdmin(String code, String name, String rawPassword) throws SQLException {
        validateRequired(code, "Admin Code");
        validateRequired(name, "Admin Name");
        validateRequired(rawPassword, "Password");

        String cleanCode = code.trim();
        if (userDAO.existsByUsername(cleanCode)) {
            throw new IllegalArgumentException("Username / Code '" + cleanCode + "' is already in use.");
        }

        String hash = PasswordUtil.hash(rawPassword);
        admin administrator = new admin(cleanCode, name.trim(), hash);
        return adminDAO.add(administrator);
    }

    public void updateAdmin(int idAdmin, int idUser, String code, String name,
            String newRawPassword) throws SQLException {
        validateRequired(code, "Admin Code");
        validateRequired(name, "Admin Name");

        admin updated = new admin(idAdmin, code.trim(), name.trim(), idUser, "");
        adminDAO.update(updated);

        if (newRawPassword != null && !newRawPassword.isBlank()) {
            updateUserPassword(idUser, newRawPassword);
        }
    }

    public void deleteAdmin(int idAdmin) throws SQLException {
        Users current = Session.getCurrentUsers();
        if (current instanceof admin currentAdmin && currentAdmin.getId_admin() == idAdmin) {
            throw new IllegalArgumentException("Cannot delete the currently logged-in admin account.");
        }
        adminDAO.delete(idAdmin);
    }

    public void updateUserPassword(int idUser, String newRawPassword) throws SQLException {
        validateRequired(newRawPassword, "New Password");
        String hash = PasswordUtil.hash(newRawPassword);
        userDAO.updatePassword(idUser, hash);
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
    
    public List<Subjects> loadScheduleSubjects() {
        return subjectDAO.load();
    }
    
    public List<Lecturers> loadScheduleLecturers() throws SQLException {
        return lecturerDAO.load();
    }
    
    public List<Room> loadScheduleRooms() {
        return roomDAO.load();
    }
    
    public List<Semesters> loadScheduleSemesters() throws SQLException {
        return semesterDAO.load();
    }
    
    public int addSchedule(Schedules schedule) throws SQLException {
        return scheduleDAO.add(schedule);
    }

    public List<Schedules> loadSchedules() throws SQLException {
        return scheduleDAO.load();
    }

    public void updateSchedule(Schedules schedule) throws SQLException {
        scheduleDAO.update(schedule);
    }

    public void deleteSchedule(int idSchedule) throws SQLException {
        scheduleDAO.delete(idSchedule);
    }
    
    // ==================== FACULTY CRUD ====================
    public boolean addFaculty(Faculty faculty) {
        return facultyDAO.add(faculty);
    }

    public List<Faculty> loadFaculty() {
        return facultyDAO.load();
    }

    public boolean updateFaculty(Faculty faculty) {
        return facultyDAO.update(faculty);
    }

    public boolean deleteFaculty(int idFaculty) {
        return facultyDAO.delete(idFaculty);
    }

    // ==================== PROGRAMS CRUD ====================
    public boolean addProgram(Programs program) {
        return programDAO.add(program);
    }

    public List<Programs> loadProgram() {
        return programDAO.load();
    }

    public boolean updateProgram(Programs program) {
        return programDAO.update(program);
    }

    public boolean deleteProgram(int idProgram) {
        return programDAO.delete(idProgram);
    }
    
    public List<Programs> loadProgramByFaculty(int idFaculty) {
        return programDAO.loadByFaculty(idFaculty);
    }

    // ==================== ROOMS CRUD ====================
    public boolean addRoom(Room room) {
        return roomDAO.add(room);
    }

    public List<Room> loadRoom() {
        return roomDAO.load();
    }

    public boolean updateRoom(Room room) {
        return roomDAO.update(room);
    }

    public boolean deleteRoom(int idRoom) {
        return roomDAO.delete(idRoom);
    }

    // ==================== SEMESTERS CRUD ====================
    public boolean addSemester(Semesters semester) {
        return semesterDAO.add(semester);
    }

    public List<Semesters> loadSemester(){
        return semesterDAO.load();
    }

    public boolean updateSemester(Semesters semester) {
        return semesterDAO.update(semester);
    }

    public boolean deleteSemester(int idSemester) {
        return semesterDAO.delete(idSemester);
    }

    // ==================== SUBJECTS CRUD ====================
    public boolean addSubject(Subjects subject) {
        return subjectDAO.add(subject);
    }

    public List<Subjects> loadSubject() {
        return subjectDAO.load();
    }

    public boolean updateSubject(Subjects subject) {
        return subjectDAO.update(subject);
    }

    public boolean deleteSubject(int idSubject) {
        return subjectDAO.delete(idSubject);
    }
}
