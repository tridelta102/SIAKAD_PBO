package siakad.app;

import javax.swing.SwingUtilities;
import siakad.view.LecturerView;
import siakad.view.LoginView;

public class main {
    public static void main(String[] args) {
//       SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));  
       SwingUtilities.invokeLater(() -> new LecturerView().setVisible(true));  
    }

}
