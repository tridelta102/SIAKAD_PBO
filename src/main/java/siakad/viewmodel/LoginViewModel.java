package siakad.viewmodel;

import java.sql.SQLException;
import siakad.auth.PasswordUtil;
import siakad.auth.Session;
import siakad.dao.UserDAO;
import siakad.model.Users;

public class LoginViewModel {

    private final UserDAO userDAO;

    public LoginViewModel() {
        this.userDAO = new UserDAO();
    }

    public Users login(String username, String rawPassword) throws SQLException {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }

        Users user = userDAO.findByUsername(username.trim());
        if (user == null) {
            return null;
        }

        boolean valid = PasswordUtil.verify(rawPassword, user.getPassword());
        if (!valid) {
            return null;
        }

        Session.Login(user);
        return user;
    }

    public void logout() {
        Session.Logout();
    }
}
