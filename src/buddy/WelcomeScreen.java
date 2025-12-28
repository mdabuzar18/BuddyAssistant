package buddy;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

public class WelcomeScreen {

    private JFrame frame;
    private JProgressBar progressBar;
    private float opacity = 0f;

    private boolean darkTheme = true;

    public WelcomeScreen() {
        initUI();
        fadeInEffect();
        startLoading();
    }

    private void initUI() {
        frame = new JFrame();
        frame.setSize(520, 320);
        frame.setLocationRelativeTo(null);
        frame.setUndecorated(true);
        frame.setLayout(new BorderLayout());
        frame.setOpacity(0f);
        frame.setShape(new RoundRectangle2D.Double(
                0, 0, 520, 320, 30, 30
        ));

        Color bgColor = darkTheme ? new Color(25, 25, 40) : Color.WHITE;
        Color titleColor = darkTheme ? Color.WHITE : Color.BLACK;
        Color subColor = darkTheme ? new Color(200, 200, 200) : Color.DARK_GRAY;

        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 20, 30, 20));

        JLabel title = new JLabel("Buddy");
        title.setFont(new Font("Segoe UI", Font.BOLD, 42));
        title.setForeground(titleColor);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Smart Desktop Assistant");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        subtitle.setForeground(subColor);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel loading = new JLabel("Initializing...");
        loading.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        loading.setForeground(subColor);
        loading.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(darkTheme ? new Color(90, 140, 255) : new Color(50, 120, 220));
        progressBar.setBackground(darkTheme ? new Color(60, 60, 80) : new Color(230, 230, 230));
        progressBar.setMaximumSize(new Dimension(350, 18));
        progressBar.setBorderPainted(false);

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(subtitle);
        panel.add(Box.createRigidArea(new Dimension(0, 35)));
        panel.add(loading);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(progressBar);

        frame.add(panel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private void fadeInEffect() {
        Timer fadeTimer = new Timer(30, e -> {
            opacity += 0.05f;
            if (opacity >= 1f) {
                opacity = 1f;
                ((Timer) e.getSource()).stop();
            }
            frame.setOpacity(opacity);
        });
        fadeTimer.start();
    }

    private void startLoading() {
        Timer loadTimer = new Timer(35, null);
        loadTimer.addActionListener(e -> {
            int value = progressBar.getValue();
            if (value < 100) {
                progressBar.setValue(value + 1);
            } else {
                loadTimer.stop();
                frame.dispose();

                BuddyDashboardUI dashboard = new BuddyDashboardUI();
                dashboard.showUI();
            }
        });
        loadTimer.start();
    }
}
