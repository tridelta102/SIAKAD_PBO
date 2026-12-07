package siakad.model;

/**
 * Lecturer profile. The login username is always the lecturer code.
 */
public class Lecturers extends Users {

    private final int id_lecturer;
    private final String code;
    private final String name;
    private final int id_program;
    private final int id_faculty;

    public Lecturers(int id_lecturer, String code, String name,
            int id_program, int id_faculty, int id_user, String password_hash) {
        super(id_user, code, password_hash, "lecturer");
        this.id_lecturer = id_lecturer;
        this.code = code;
        this.name = name;
        this.id_program = id_program;
        this.id_faculty = id_faculty;
    }

    public Lecturers(String code, String name,
            int id_program, int id_faculty, String password_hash) {
        this(0, code, name, id_program, id_faculty, 0, password_hash);
    }

    public int getId_lecturer() {
        return id_lecturer;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getId_program() {
        return id_program;
    }

    public int getId_faculty() {
        return id_faculty;
    }

    @Override
    public String getRole() {
        return "lecturer";
    }

    @Override
    public String getIdentifier() {
        return code;
    }
}
