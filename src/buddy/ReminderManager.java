package buddy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ReminderManager - stores reminders with integer ids, supports add/remove/list.
 */
public class ReminderManager {

    private final List<ReminderEntry> reminders = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    public static class ReminderEntry {
        private final int id;
        private final String title;
        private final String description;

        public ReminderEntry(int id, String title, String description) {
            this.id = id;
            this.title = title;
            this.description = description;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }

        @Override
        public String toString() {
            return id + " - " + title + " : " + description;
        }
    }

    /**
     * Add reminder, returns generated id.
     */
    public int addReminder(String title, String description) {
        int id = idCounter.getAndIncrement();
        ReminderEntry r = new ReminderEntry(id, title, description);
        synchronized (reminders) {
            reminders.add(r);
        }
        return id;
    }

    /**
     * Remove reminder by id. Returns true if removed.
     */
    public boolean removeReminder(int id) {
        synchronized (reminders) {
            Iterator<ReminderEntry> it = reminders.iterator();
            while (it.hasNext()) {
                if (it.next().getId() == id) {
                    it.remove();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Get copy of reminders list.
     */
    public List<ReminderEntry> getReminders() {
        synchronized (reminders) {
            return new ArrayList<>(reminders);
        }
    }

    public String getFormattedReminders() {
        List<ReminderEntry> list = getReminders();
        if (list.isEmpty()) return "No reminders added yet.";
        StringBuilder sb = new StringBuilder();
        for (ReminderEntry r : list) {
            sb.append(r.toString()).append("\n");
        }
        return sb.toString();
    }
}
