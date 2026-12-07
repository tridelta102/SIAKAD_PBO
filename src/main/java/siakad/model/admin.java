package siakad.model;

/**
 * Admin profile. The login username is always the admin code.
 * The class name follows the existing table name {@code admin}.
 */
public class admin extends Users {

    private final int id_admin;
    private final String code;
    private final String name;

    public admin(int id_admin, String code, String name,
            int id_user, String password_hash) {
        super(id_user, code, password_hash, "admin");
        this.id_admin = id_admin;
        this.code = code;
        this.name = name;
    }

    public admin(String code, String name, String password_hash) {
        this(0, code, name, 0, password_hash);
    }

    public int getId_admin() {
        return id_admin;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    @Override
    public String getRole() {
        return "admin";
    }

    @Override
    public String getIdentifier() {
        return code;
    }
}
