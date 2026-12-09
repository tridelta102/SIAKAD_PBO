package siakad.app;

import javax.swing.SwingUtilities;
import siakad.view.*;

public class main {
    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
        SwingUtilities.invokeLater(() -> new LecturerView().setVisible(true));
    }

}
