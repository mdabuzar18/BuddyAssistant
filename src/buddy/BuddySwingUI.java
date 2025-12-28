package buddy;

import javax.swing.*;
import java.awt.*;

public class BuddySwingUI {

    private JFrame frame;
    private JLabel statusLabel;
    private JTextArea commandArea;
    private JTextArea responseArea;
    private JButton listenButton;
    private boolean isListening = false;

    private VoiceRecognizer voiceRecognizer;
    private VoiceSpeaker voiceSpeaker;
    private CommandProcessor commandProcessor;

    public BuddySwingUI() {
        voiceRecognizer = new VoiceRecognizer(this::onCommandRecognized);
        voiceSpeaker = new VoiceSpeaker();
        commandProcessor = new CommandProcessor();
        initUI();
    }

    private void initUI() {
        frame = new JFrame("Buddy - Voice Controlled Desktop Assistant");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(650, 450);

        statusLabel = new JLabel("Status: Idle");
        commandArea = new JTextArea(10, 40);
        responseArea = new JTextArea(10, 40);
        commandArea.setEditable(false);
        responseArea.setEditable(false);

        listenButton = new JButton("Start Listening");
        listenButton.addActionListener(e -> toggleListening());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(statusLabel, BorderLayout.WEST);
        topPanel.add(listenButton, BorderLayout.EAST);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1));
        centerPanel.add(new JScrollPane(commandArea));
        centerPanel.add(new JScrollPane(responseArea));

        frame.setLayout(new BorderLayout());
        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(centerPanel, BorderLayout.CENTER);
    }

    public void showUI() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void toggleListening() {
        if (!isListening) {
            statusLabel.setText("Status: Listening...");
            listenButton.setText("Stop Listening");
            isListening = true;
            voiceRecognizer.startListening();
        } else {
            statusLabel.setText("Status: Idle");
            listenButton.setText("Start Listening");
            isListening = false;
            voiceRecognizer.stopListening();
        }
    }

    private void onCommandRecognized(String commandText) {
        SwingUtilities.invokeLater(() -> {
            commandArea.append("You said: " + commandText + "\n");
            CommandResult result = commandProcessor.processCommand(commandText);
            responseArea.append("Buddy: " + result.getResponseText() + "\n");
            voiceSpeaker.speak(result.getResponseText());
        });
    }
}
