package buddy;

public class Reminder {
    private final String title;
    private final String description;

    public Reminder(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String toFormattedString() {
        return "• " + title + " - " + description;
    }
}
