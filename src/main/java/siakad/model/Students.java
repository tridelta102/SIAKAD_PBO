package siakad.model;

/**
 * Student profile. The login username is always the student number (NIM).
 */
public class Students extends Users {

    private final int id_student;
    private final String number;
    private final String name;
    private final String gpa;
    private final int id_program;
    private final int id_faculty;

    public Students(int id_student, String number, String name, String gpa,
            int id_program, int id_faculty, int id_user, String password_hash) {
        super(id_user, number, password_hash, "student");
        this.id_student = id_student;
        this.number = number;
        this.name = name;
        this.gpa = gpa;
        this.id_program = id_program;
        this.id_faculty = id_faculty;
    }

    public Students(String number, String name, String gpa,
            int id_program, int id_faculty, String password_hash) {
        this(0, number, name, gpa, id_program, id_faculty, 0, password_hash);
    }

    public int getId_student() {
        return id_student;
    }

    public String getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public String getGpa() {
        return gpa;
    }

    public int getId_program() {
        return id_program;
    }

    public int getId_faculty() {
        return id_faculty;
    }
    
    @Override
    public String getRole() {
        return "student";
    }

    @Override
    public String getIdentifier() {
        return number;
    }
}
