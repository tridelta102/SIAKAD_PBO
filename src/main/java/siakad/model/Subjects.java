package siakad.model;

public class Subjects {
    private int idSubject;
    private String code;
    private String name;
    private int credit;
    private int idProgram;
    private int idFaculty;

    public Subjects(int idSubject, String code, String name, int credit, int idProgram, int idFaculty) {
        this.idSubject = idSubject;
        this.code = code;
        this.name = name;
        this.credit = credit;
        this.idProgram = idProgram;
        this.idFaculty = idFaculty;
    }

    public Subjects(String code, String name, int credit, int idProgram, int idFaculty) {
        this.code = code;
        this.name = name;
        this.credit = credit;
        this.idProgram = idProgram;
        this.idFaculty = idFaculty;
    }

    public int getIdSubject() {
        return idSubject;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getCredit() {
        return credit;
    }

    public int getIdProgram() {
        return idProgram;
    }

    public int getIdFaculty() {
        return idFaculty;
    }
}
