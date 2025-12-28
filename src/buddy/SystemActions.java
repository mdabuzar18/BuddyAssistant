package buddy;

import java.io.IOException;

public class SystemActions {

    private static final String OS = System.getProperty("os.name").toLowerCase();

    private static boolean isWindows() {
        return OS.contains("win");
    }

    private static boolean isMac() {
        return OS.contains("mac");
    }

    // ---------- Calculator ----------
    public static String openCalculator() {
        try {
            if (isWindows()) {
                Runtime.getRuntime().exec("calc");
            } else if (isMac()) {
                Runtime.getRuntime().exec("open -a Calculator");
            } else {
                return "Unsupported OS for calculator (only Windows and macOS supported).";
            }
            return "Opening Calculator.";
        } catch (IOException e) {
            return "Failed to open Calculator: " + e.getMessage();
        }
    }

    // ---------- Text editor (cross-platform wrapper) ----------
    public static String openTextEditor() {
        try {
            if (isWindows()) {
                Runtime.getRuntime().exec("notepad");
            } else if (isMac()) {
                Runtime.getRuntime().exec("open -a TextEdit");
            } else {
                return "Unsupported OS for text editor (only Windows and macOS supported).";
            }
            return "Opening text editor.";
        } catch (IOException e) {
            return "Failed to open text editor: " + e.getMessage();
        }
    }

    // ---------- openNotepad() kept for backwards compatibility ----------
    // Some places in code may call openNotepad(); forward that to openTextEditor()
    public static String openNotepad() {
        return openTextEditor();
    }

    // You can add more cross-platform helpers here (openExplorer, shutdown, etc.)
}

