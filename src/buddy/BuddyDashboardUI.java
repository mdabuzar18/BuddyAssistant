package buddy;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * BuddyDashboardUI - updated with:
 * - Alarms listing & delete
 * - Reminders add/delete via JList
 * - Notes tab (add, view, delete)
 * - Dark theme toggle (improved)
 */
public class BuddyDashboardUI {

    private JFrame frame;
    private JLabel dateTimeLabel;
    private JTextArea logArea;

    private AlarmManager alarmManager;
    private ReminderManager reminderManager;
    private NotesManager notesManager;
    private ChatBotEngine chatBot;

    // UI models
    private DefaultListModel<AlarmManager.AlarmEntry> alarmListModel;
    private DefaultListModel<ReminderManager.ReminderEntry> reminderListModel;
    private DefaultListModel<NotesManager.Note> notesListModel;

    // theme flag
    private boolean darkTheme = false;

    public BuddyDashboardUI() {
        alarmManager = new AlarmManager(this::showNotification);
        reminderManager = new ReminderManager();
        notesManager = new NotesManager();
        chatBot = new ChatBotEngine();

        initUI();
        startClock();
        refreshAllLists();
    }

    private void initUI() {
        frame = new JFrame("Buddy - Smart Desktop Assistant");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 650);
        frame.setLocationRelativeTo(null);

        // top bar with theme toggle
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("Buddy - Desktop Assistant");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        dateTimeLabel = new JLabel();
        dateTimeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JCheckBox darkToggle = new JCheckBox("Dark Theme");
        darkToggle.addActionListener(e -> {
            darkTheme = darkToggle.isSelected();
            applyTheme(darkTheme);
        });
        rightTop.add(darkToggle);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(rightTop, BorderLayout.CENTER);
        topPanel.add(dateTimeLabel, BorderLayout.EAST);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.addTab("Home", createHomePanel());
        tabbedPane.addTab("Browser", createBrowserPanel());
        tabbedPane.addTab("Alarms", createAlarmPanel());
        tabbedPane.addTab("Reminders", createReminderPanel());
        tabbedPane.addTab("Notes", createNotesPanel());
        tabbedPane.addTab("Chat", createChatPanel());

        logArea = new JTextArea(5, 50);
        logArea.setEditable(false);
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Activity Log"));

        frame.setLayout(new BorderLayout());
        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.add(logScroll, BorderLayout.SOUTH);
    }

    public void showUI() {
        applyTheme(false); // default light theme
        frame.setVisible(true);
    }

    // ---------------- HOME ----------------
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton openBrowserBtn = new JButton("Open Default Browser");
        openBrowserBtn.addActionListener(e -> openURL("https://www.google.com"));

        JButton quickAlarmBtn = new JButton("Set 1-Minute Alarm");
        quickAlarmBtn.addActionListener(e -> {
            int id = alarmManager.setAlarmInMinutes("Quick Alarm", 1);
            appendLog("Quick alarm set (id " + id + ") for 1 minute from now.");
            refreshAlarmList();
        });

        JButton addReminderBtn = new JButton("Add Sample Reminder");
        addReminderBtn.addActionListener(e -> {
            int id = reminderManager.addReminder("Submit Assignment", "Submit MCA project assignment tomorrow.");
            appendLog("Sample reminder added (id " + id + ").");
            refreshReminderList();
            JOptionPane.showMessageDialog(frame, "Sample reminder added in Reminders tab.");
        });

        JButton aboutBtn = new JButton("About Buddy");
        aboutBtn.addActionListener(e -> {
            String msg = """
                    Buddy - Smart Desktop Assistant
                    --------------------------------
                    Features:
                    • Open browser and websites
                    • Set alarms (with listing & delete)
                    • Manage reminders (add & delete)
                    • Notes (add, view, delete)
                    • Chatbot-style query answering
                    • Dark theme toggle

                    Future Scope:
                    • Voice-based commands (Sphinx4 / FreeTTS)
                    • OS-level integration
                    """;
            JOptionPane.showMessageDialog(frame, msg, "About Buddy", JOptionPane.INFORMATION_MESSAGE);
        });

        panel.add(openBrowserBtn);
        panel.add(quickAlarmBtn);
        panel.add(addReminderBtn);
        panel.add(aboutBtn);

        return panel;
    }

    // ---------------- BROWSER ----------------
    private JPanel createBrowserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 3, 10, 10));

        JButton googleBtn = new JButton("Google");
        googleBtn.addActionListener(e -> openURL("https://www.google.com"));

        JButton youtubeBtn = new JButton("YouTube");
        youtubeBtn.addActionListener(e -> openURL("https://www.youtube.com"));

        JButton dsatmBtn = new JButton("DSATM College");
        dsatmBtn.addActionListener(e -> openURL("https://dsatm.edu.in"));

        JButton gmailBtn = new JButton("Gmail");
        gmailBtn.addActionListener(e -> openURL("https://mail.google.com"));

        JButton chatgptBtn = new JButton("ChatGPT");
        chatgptBtn.addActionListener(e -> openURL("https://chat.openai.com"));

        JButton customBtn = new JButton("Custom URL");
        customBtn.addActionListener(this::openCustomURL);

        buttonsPanel.add(googleBtn);
        buttonsPanel.add(youtubeBtn);
        buttonsPanel.add(dsatmBtn);
        buttonsPanel.add(gmailBtn);
        buttonsPanel.add(chatgptBtn);
        buttonsPanel.add(customBtn);

        panel.add(buttonsPanel, BorderLayout.CENTER);
        return panel;
    }

    // ---------------- ALARMS (with list + delete) ----------------
    private JPanel createAlarmPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topForm = new JPanel(new GridLayout(4, 2, 10, 10));
        JTextField labelField = new JTextField();

        Integer[] hours = new Integer[24];
        for (int i = 0; i < 24; i++) hours[i] = i;
        JComboBox<Integer> hourBox = new JComboBox<>(hours);

        Integer[] mins = new Integer[60];
        for (int i = 0; i < 60; i++) mins[i] = i;
        JComboBox<Integer> minuteBox = new JComboBox<>(mins);

        topForm.add(new JLabel("Alarm Label:"));
        topForm.add(labelField);
        topForm.add(new JLabel("Hour (0-23):"));
        topForm.add(hourBox);
        topForm.add(new JLabel("Minute (0-59):"));
        topForm.add(minuteBox);

        JButton setAlarmBtn = new JButton("Set Alarm");
        topForm.add(new JLabel());
        topForm.add(setAlarmBtn);

        panel.add(topForm, BorderLayout.NORTH);

        // Alarm list and delete
        alarmListModel = new DefaultListModel<>();
        JList<AlarmManager.AlarmEntry> alarmJList = new JList<>(alarmListModel);
        alarmJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane alarmScroll = new JScrollPane(alarmJList);
        alarmScroll.setBorder(BorderFactory.createTitledBorder("Scheduled Alarms"));

        JPanel listActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton deleteAlarmBtn = new JButton("Delete Selected Alarm");
        listActions.add(deleteAlarmBtn);

        panel.add(alarmScroll, BorderLayout.CENTER);
        panel.add(listActions, BorderLayout.SOUTH);

        setAlarmBtn.addActionListener(e -> {
            String label = labelField.getText().trim();
            if (label.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter alarm label first.");
                return;
            }
            int chosenHour = (int) hourBox.getSelectedItem();
            int chosenMinute = (int) minuteBox.getSelectedItem();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime target = now.withHour(chosenHour).withMinute(chosenMinute).withSecond(0).withNano(0);
            if (!target.isAfter(now)) target = target.plusDays(1);
            long diffMillis = Duration.between(now, target).toMillis();
            int minsDelay = (int) (diffMillis / (60 * 1000));
            if (minsDelay <= 0) minsDelay = 1;
            int id = alarmManager.setAlarmInMinutes(label, minsDelay);
            appendLog("Alarm set (id " + id + "): " + label + " at " + String.format("%02d:%02d", chosenHour, chosenMinute));
            refreshAlarmList();
        });

        deleteAlarmBtn.addActionListener(e -> {
            AlarmManager.AlarmEntry sel = alarmJList.getSelectedValue();
            if (sel == null) {
                JOptionPane.showMessageDialog(frame, "Select an alarm to delete.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(frame, "Delete alarm: " + sel.toString() + " ?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            boolean ok = alarmManager.cancelAlarm(sel.getId());
            if (ok) {
                appendLog("Alarm cancelled (id " + sel.getId() + ")");
            } else {
                appendLog("Failed to cancel alarm (id " + sel.getId() + ")");
            }
            refreshAlarmList();
        });

        return panel;
    }

    // ---------------- REMINDERS (add + delete with JList) ----------------
    private JPanel createReminderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField titleField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);

        inputPanel.add(new JLabel("Title:"));
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(new JScrollPane(descArea));

        JButton addReminderBtn = new JButton("Add Reminder");
        inputPanel.add(new JLabel());
        inputPanel.add(addReminderBtn);

        reminderListModel = new DefaultListModel<>();
        JList<ReminderManager.ReminderEntry> reminderJList = new JList<>(reminderListModel);
        reminderJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane reminderScroll = new JScrollPane(reminderJList);
        reminderScroll.setBorder(BorderFactory.createTitledBorder("Your Reminders"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton deleteReminderBtn = new JButton("Delete Selected Reminder");
        actions.add(deleteReminderBtn);

        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(reminderScroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        addReminderBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String desc = descArea.getText().trim();
            if (title.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter both title and description.");
                return;
            }
            int id = reminderManager.addReminder(title, desc);
            appendLog("Reminder added (id " + id + "): " + title);
            titleField.setText("");
            descArea.setText("");
            refreshReminderList();
        });

        deleteReminderBtn.addActionListener(e -> {
            ReminderManager.ReminderEntry sel = reminderJList.getSelectedValue();
            if (sel == null) {
                JOptionPane.showMessageDialog(frame, "Select a reminder to delete.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(frame, "Delete reminder: " + sel.toString() + " ?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            boolean ok = reminderManager.removeReminder(sel.getId());
            if (ok) appendLog("Reminder deleted (id " + sel.getId() + ")");
            else appendLog("Failed to delete reminder (id " + sel.getId() + ")");
            refreshReminderList();
        });

        return panel;
    }

    // ---------------- NOTES (add, view, delete) ----------------
    private JPanel createNotesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField titleField = new JTextField();
        JTextArea contentArea = new JTextArea(6, 20);
        inputPanel.add(new JLabel("Title:"));
        inputPanel.add(titleField);
        inputPanel.add(new JLabel("Content:"));
        inputPanel.add(new JScrollPane(contentArea));

        JButton addNoteBtn = new JButton("Add Note");
        inputPanel.add(new JLabel());
        inputPanel.add(addNoteBtn);

        notesListModel = new DefaultListModel<>();
        JList<NotesManager.Note> notesJList = new JList<>(notesListModel);
        notesJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane notesScroll = new JScrollPane(notesJList);
        notesScroll.setBorder(BorderFactory.createTitledBorder("Your Notes"));

        JPanel noteActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton viewNoteBtn = new JButton("View Selected Note");
        JButton deleteNoteBtn = new JButton("Delete Selected Note");
        noteActions.add(viewNoteBtn);
        noteActions.add(deleteNoteBtn);

        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(notesScroll, BorderLayout.CENTER);
        panel.add(noteActions, BorderLayout.SOUTH);

        addNoteBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String content = contentArea.getText().trim();
            if (title.isEmpty() || content.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter both title and content.");
                return;
            }
            int id = notesManager.addNote(title, content);
            appendLog("Note added (id " + id + "): " + title);
            titleField.setText("");
            contentArea.setText("");
            refreshNotesList();
        });

        viewNoteBtn.addActionListener(e -> {
            NotesManager.Note sel = notesJList.getSelectedValue();
            if (sel == null) {
                JOptionPane.showMessageDialog(frame, "Select a note to view.");
                return;
            }
            String msg = "Title: " + sel.getTitle() + "\n\n" + sel.getContent();
            JOptionPane.showMessageDialog(frame, msg, "Note ID " + sel.getId(), JOptionPane.INFORMATION_MESSAGE);
        });

        deleteNoteBtn.addActionListener(e -> {
            NotesManager.Note sel = notesJList.getSelectedValue();
            if (sel == null) {
                JOptionPane.showMessageDialog(frame, "Select a note to delete.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(frame, "Delete note: " + sel.toString() + " ?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            boolean ok = notesManager.removeNote(sel.getId());
            if (ok) appendLog("Note deleted (id " + sel.getId() + ")");
            else appendLog("Failed to delete note (id " + sel.getId() + ")");
            refreshNotesList();
        });

        return panel;
    }

    // ---------------- CHAT ----------------
    private JPanel createChatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JTextArea chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createTitledBorder("Chat with Buddy"));

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JTextField inputField = new JTextField();
        JButton sendButton = new JButton("Send");

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        Runnable sendAction = () -> {
            String message = inputField.getText().trim();
            if (message.isEmpty()) return;

            chatArea.append("You: " + message + "\n");
            appendLog("Chat query: " + message);

            String reply = chatBot.getReply(message);
            chatArea.append("Buddy: " + reply + "\n\n");
            appendLog("Chat reply: " + reply);

            inputField.setText("");
        };

        sendButton.addActionListener(e -> sendAction.run());
        inputField.addActionListener(e -> sendAction.run());

        panel.add(chatScroll, BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);

        chatArea.append("Buddy: Hi! I am your desktop assistant. Ask me about time, date, features,\n");
        chatArea.append("       or just type 'help' to see what I can do.\n\n");

        return panel;
    }

    // ---------------- Utilities ----------------

    private void openCustomURL(ActionEvent e) {
        String url = JOptionPane.showInputDialog(frame, "Enter website URL (with https://):", "https://");
        if (url != null && !url.trim().isEmpty()) openURL(url.trim());
    }

    private void openURL(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
            appendLog("Opened URL: " + url);
        } catch (Exception ex) {
            appendLog("Failed to open URL: " + url);
            JOptionPane.showMessageDialog(frame, "Error opening browser:\n" + ex.getMessage());
        }
    }

    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            String text = now.format(DateTimeFormatter.ofPattern("dd MMM yyyy | HH:mm:ss"));
            dateTimeLabel.setText(text);
        });
        timer.start();
    }

    private void appendLog(String msg) {
        if (logArea == null) return;
        logArea.append(msg + "\n");
    }

    // Refresh lists from managers
    private void refreshAlarmList() {
        SwingUtilities.invokeLater(() -> {
            if (alarmListModel == null) alarmListModel = new DefaultListModel<>();
            alarmListModel.clear();
            List<AlarmManager.AlarmEntry> list = alarmManager.getAlarms();
            list.sort((a,b) -> a.getTargetTime().compareTo(b.getTargetTime()));
            for (AlarmManager.AlarmEntry e : list) alarmListModel.addElement(e);
        });
    }

    private void refreshReminderList() {
        SwingUtilities.invokeLater(() -> {
            if (reminderListModel == null) reminderListModel = new DefaultListModel<>();
            reminderListModel.clear();
            for (ReminderManager.ReminderEntry r : reminderManager.getReminders()) reminderListModel.addElement(r);
        });
    }

    private void refreshNotesList() {
        SwingUtilities.invokeLater(() -> {
            if (notesListModel == null) notesListModel = new DefaultListModel<>();
            notesListModel.clear();
            for (NotesManager.Note n : notesManager.getNotes()) notesListModel.addElement(n);
        });
    }

    private void refreshAllLists() {
        refreshAlarmList();
        refreshReminderList();
        refreshNotesList();
    }

    // Called by AlarmManager when an alarm fires
    public void showNotification(int alarmId, String title, String message) {
        appendLog("ALARM FIRED (id " + alarmId + "): " + title + " - " + message);
        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
        refreshAlarmList();
    }

    // ---------------- Theme methods (improved) ----------------

    // Theme application (improved)
    private void applyTheme(boolean dark) {
        darkTheme = dark; // update flag used elsewhere
        Color bg = dark ? new Color(34, 34, 34) : new Color(245, 245, 245);
        Color fg = dark ? new Color(220, 220, 220) : Color.BLACK;
        Color areaBg = dark ? new Color(45, 45, 45) : Color.WHITE;
        Color buttonBg = dark ? new Color(70, 70, 70) : new Color(240, 240, 240);
        Color selectionBg = dark ? new Color(80, 120, 180) : new Color(200, 220, 255);
        Color selectionFg = dark ? Color.WHITE : Color.BLACK;

        // Frame background
        frame.getContentPane().setBackground(bg);

        // Walk component tree and apply theme
        for (Component c : frame.getContentPane().getComponents()) {
            setComponentTheme(c, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
        }

        // Extra: update tab backgrounds & titles explicitly if any JTabbedPane
        SwingUtilities.invokeLater(() -> {
            for (Component c : frame.getContentPane().getComponents()) {
                applyTabStylesRecursively(c, bg, fg);
            }
            SwingUtilities.updateComponentTreeUI(frame);
        });
    }

    /**
     * Recursively set theme for components with more explicit handling for common Swing types.
     */
    private void setComponentTheme(Component comp, Color bg, Color fg, Color areaBg,
                                   Color buttonBg, Color selectionBg, Color selectionFg) {
        try {
            if (comp instanceof JPanel) {
                comp.setBackground(bg);
                for (Component child : ((JPanel) comp).getComponents()) {
                    setComponentTheme(child, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
                }
            } else if (comp instanceof JTabbedPane) {
                JTabbedPane tp = (JTabbedPane) comp;
                tp.setBackground(bg);
                tp.setForeground(fg);
                // style each tab component as well
                for (int i = 0; i < tp.getTabCount(); i++) {
                    Component tabComp = tp.getComponentAt(i);
                    if (tabComp != null) setComponentTheme(tabComp, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
                    try { tp.setBackgroundAt(i, bg); tp.setForegroundAt(i, fg); } catch (Exception ignored) {}
                }
            } else if (comp instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) comp;
                sp.setBackground(bg);
                JViewport vp = sp.getViewport();
                if (vp != null) {
                    Component view = vp.getView();
                    if (view != null) {
                        view.setBackground(areaBg);
                        view.setForeground(fg);
                        if (view instanceof JTextArea) {
                            ((JTextArea) view).setCaretColor(fg);
                        } else if (view instanceof JList) {
                            JList<?> list = (JList<?>) view;
                            list.setBackground(areaBg);
                            list.setForeground(fg);
                            list.setSelectionBackground(selectionBg);
                            list.setSelectionForeground(selectionFg);
                        }
                    }
                }
                // Also style scrollpane components
                for (Component child : sp.getComponents()) {
                    setComponentTheme(child, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
                }
            } else if (comp instanceof JLabel) {
                comp.setForeground(fg);
                comp.setBackground(bg);
            } else if (comp instanceof JButton) {
                JButton b = (JButton) comp;
                b.setBackground(buttonBg);
                b.setForeground(fg);
                b.setOpaque(true);
                b.setBorderPainted(false);
            } else if (comp instanceof JTextArea) {
                JTextArea ta = (JTextArea) comp;
                ta.setBackground(areaBg);
                ta.setForeground(fg);
                ta.setCaretColor(fg);
                ta.setOpaque(true);
            } else if (comp instanceof JTextField) {
                JTextField tf = (JTextField) comp;
                tf.setBackground(areaBg);
                tf.setForeground(fg);
                tf.setCaretColor(fg);
                tf.setOpaque(true);
            } else if (comp instanceof JList) {
                JList<?> list = (JList<?>) comp;
                list.setBackground(areaBg);
                list.setForeground(fg);
                list.setSelectionBackground(selectionBg);
                list.setSelectionForeground(selectionFg);
            } else if (comp instanceof JViewport) {
                Component view = ((JViewport) comp).getView();
                if (view != null) setComponentTheme(view, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
            } else if (comp instanceof JSplitPane) {
                for (Component child : ((JSplitPane) comp).getComponents())
                    setComponentTheme(child, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
            } else if (comp instanceof JMenuBar) {
                comp.setBackground(bg);
                comp.setForeground(fg);
                for (Component child : ((JMenuBar) comp).getComponents())
                    setComponentTheme(child, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
            } else if (comp instanceof JComponent) {
                // generic fallback: try to set foreground/background if applicable
                comp.setBackground(bg);
                comp.setForeground(fg);
                if (comp instanceof Container) {
                    for (Component child : ((Container) comp).getComponents())
                        setComponentTheme(child, bg, fg, areaBg, buttonBg, selectionBg, selectionFg);
                }
            }
            // If component has a titled border, update its title color
            if (comp instanceof JComponent) {
                javax.swing.border.Border br = ((JComponent) comp).getBorder();
                if (br instanceof javax.swing.border.TitledBorder) {
                    ((javax.swing.border.TitledBorder) br).setTitleColor(fg);
                }
            }
        } catch (Exception ex) {
            // avoid theme crashes — log silently
            System.err.println("Theme apply warning: " + ex.getMessage());
        }
    }

    /**
     * Additional pass to ensure tab components & nested panels get themed (safe-guard).
     */
    private void applyTabStylesRecursively(Component comp, Color bg, Color fg) {
        if (comp instanceof JTabbedPane) {
            JTabbedPane tp = (JTabbedPane) comp;
            for (int i = 0; i < tp.getTabCount(); i++) {
                Component tab = tp.getComponentAt(i);
                if (tab != null) setComponentTheme(tab, bg, fg, darkTheme ? new Color(45,45,45) : Color.WHITE,
                        darkTheme ? new Color(70,70,70) : new Color(240,240,240),
                        darkTheme ? new Color(80,120,180) : new Color(200,220,255),
                        darkTheme ? Color.WHITE : Color.BLACK);
            }
        } else if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) applyTabStylesRecursively(child, bg, fg);
        }
    }
}