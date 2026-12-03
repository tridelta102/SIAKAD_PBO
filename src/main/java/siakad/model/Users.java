
package siakad.model;

public abstract class Users {
    private int id_user;
    private String username;
    private String password;
    private String role;

    protected Users(int id_user, String username, String password, String role) {
        this.id_user = id_user;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getId_user() {
        return id_user;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public abstract String getRole();
    public abstract String getName();
    public abstract String getIdentifier();
    
    
}
