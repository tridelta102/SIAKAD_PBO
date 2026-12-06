
package siakad.model;

public abstract class Users {
    private int id_user;
    private String username;
    private String password_hash;
    private String role;

    protected Users(int id_user, String username, String password_hash, String role) {
        this.id_user = id_user;
        this.username = username;
        this.password_hash = password_hash;
        this.role = role;
    }

    public int getId_user() {
        return id_user;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password_hash;
    }

    public abstract String getRole();
    public abstract String getName();
    public abstract String getIdentifier();
    
    
}
