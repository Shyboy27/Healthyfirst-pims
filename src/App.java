

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Entry point of the program. 
public class App {

    public static void main(String[] args) {
        // Set the look and feel to the system's default.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        Utils.setDefaultFont();

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
