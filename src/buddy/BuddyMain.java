package buddy;

import javax.swing.SwingUtilities;

public class BuddyMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new WelcomeScreen();
        });
    }
}
