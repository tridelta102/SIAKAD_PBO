package siakad.model;

public class Programs {
    private int idProgram;
    private String code;
    private String name;
    private int idFaculty;

    public Programs(int idProgram, String code, String name, int idFaculty) {
        this.idProgram = idProgram;
        this.code = code;
        this.name = name;
        this.idFaculty = idFaculty;
    }

    public Programs(String code, String name, int idFaculty) {
        this.code = code;
        this.name = name;
        this.idFaculty = idFaculty;
    }

    public int getIdProgram() {
        return idProgram;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getIdFaculty() {
        return idFaculty;
    }
}
