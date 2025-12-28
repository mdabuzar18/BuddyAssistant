package buddy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatBotEngine {

    public String getReply(String userInput) {
        if (userInput == null || userInput.isBlank()) {
            return "I didn't receive anything. Can you type again?";
        }

        String msg = userInput.toLowerCase().trim();

        // ====== GREETINGS ======
        if (msg.contains("hello") || msg.contains("hi") || msg.contains("hey")) {
            return "Hello! I am Buddy, your desktop assistant. How can I help you?";
        }

        // ====== HELP & FEATURES ======
        if (msg.contains("help") || msg.contains("what can you do") || msg.contains("features")) {
            return """
                    I can do several things:
                    • Open websites (Google, YouTube, Gmail, etc.) from the Browser tab.
                    • Set alarms for a future time in the Alarms tab.
                    • Store and show reminders in the Reminders tab.
                    • Open Calculator from here.
                    • Tell jokes and motivational quotes.
                    • Answer basic queries like time, date and project info.
                    """;
        }

        // ====== TIME ======
        if (msg.contains("time")) {
            LocalDateTime now = LocalDateTime.now();
            String t = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            return "The current time is " + t + ".";
        }

        // ====== DATE / DAY ======
        if (msg.contains("date") || msg.contains("day") || msg.contains("today")) {
            LocalDateTime now = LocalDateTime.now();
            String d = now.format(DateTimeFormatter.ofPattern("dd MMMM yyyy, EEEE"));
            return "Today is " + d + ".";
        }

        // ====== OPEN CALCULATOR ======
        if (msg.contains("calculator") || msg.contains("calc")) {
            // Uses SystemActions to actually open the calculator
            String result = SystemActions.openCalculator();
            return result + " (command given from chat)";
        }

        // ====== JOKES ======
        if (msg.contains("joke") || msg.contains("funny")) {
            return FunActions.randomJoke();
        }

        // ====== MOTIVATIONAL QUOTES ======
        if (msg.contains("motivation") || msg.contains("motivational")
                || msg.contains("inspire") || msg.contains("quote")) {
            return FunActions.randomQuote();
        }

        // ====== PROJECT INFO ======
        if (msg.contains("who are you") || msg.contains("what is buddy")) {
            return "I am Buddy, a Java-based desktop assistant created as a mini-project. I help automate simple tasks.";
        }

        if (msg.contains("language") || msg.contains("java")) {
            return "I am completely built using core Java and Swing for the user interface. No JavaScript or other languages are used.";
        }

        // ====== ALARM / REMINDER / BROWSER HINTS ======
        if (msg.contains("alarm")) {
            return "You can set alarms in the 'Alarms' tab by selecting a time and label.";
        }

        if (msg.contains("reminder")) {
            return "You can add reminders in the 'Reminders' tab with a title and description. I will list them for you there.";
        }

        if (msg.contains("browser") || msg.contains("google") || msg.contains("youtube")) {
            return "Use the 'Browser' tab to open Google, YouTube, Gmail, your college site or any custom URL.";
        }

        // ====== THANKS ======
        if (msg.contains("thank")) {
            return "You're welcome! Happy to help 😊";
        }

        // ====== DEFAULT FALLBACK ======
        return "I'm not sure about that yet. Try asking me to open the calculator, tell a joke, "
                + "give a motivational quote, or ask about time, date, alarms, reminders or features.";
    }
}
