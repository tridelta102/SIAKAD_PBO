package siakad.model;

public class Faculty {
    private int idFaculty;
    private String code;
    private String name;

    // Constructor with all fields
    public Faculty(int idFaculty, String code, String name) {
        this.idFaculty = idFaculty;
        this.code = code;
        this.name = name;
    }

    // Constructor without ID (for adding new data)
    public Faculty(String code, String name) {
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
}
