package buddy;

import javax.swing.*;

public class VoiceRecognizer {

    public interface CommandListener {
        void onCommand(String text);
    }

    private CommandListener listener;
    private boolean running = false;

    public VoiceRecognizer(CommandListener listener) {
        this.listener = listener;
    }

    public void startListening() {
        running = true;

        new Thread(() -> {
            while (running) {
                String input = JOptionPane.showInputDialog(
                        null,
                        "Speak your command (type here):",
                        "Buddy - Voice Input Simulation",
                        JOptionPane.QUESTION_MESSAGE
                );

                if (input == null) {
                    stopListening();
                    return;
                }

                if (!input.trim().isEmpty()) {
                    listener.onCommand(input.trim());
                }

                try { Thread.sleep(300); } catch (Exception e) {}
            }
        }).start();
    }

    public void stopListening() {
        running = false;
    }
}
