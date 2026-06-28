import javax.swing.UIManager;
import view.LoginForm;

public class Main {

    public static void main(String[] args) {
        try {
            // Set System Look & Feel for native rendering quality (makes fonts and spacing clean)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Could not set Look & Feel: " + e.getMessage());
        }

        // Run Swing application in Event Dispatch Thread (thread-safe practice)
        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginForm();
        });
    }
}