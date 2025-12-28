package buddy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * AlarmManager - schedules alarms and allows listing & cancellation.
 * Uses ScheduledExecutorService and returns integer alarm IDs.
 */
public class AlarmManager {

    public interface AlarmListener {
        void onAlarm(int alarmId, String title, String message);
    }

    private final AlarmListener listener;
    private final ScheduledExecutorService scheduler;
    private final AtomicInteger idCounter;
    private final ConcurrentHashMap<Integer, ScheduledFuture<?>> futures;
    private final ConcurrentHashMap<Integer, AlarmEntry> alarms;

    public AlarmManager(AlarmListener listener) {
        this.listener = listener;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "AlarmManager");
            t.setDaemon(true);
            return t;
        });
        this.idCounter = new AtomicInteger(1);
        this.futures = new ConcurrentHashMap<>();
        this.alarms = new ConcurrentHashMap<>();
    }

    /**
     * Schedule an alarm after given minutes. Returns alarm id.
     */
    public int setAlarmInMinutes(String label, int minutes) {
        long delayMillis = Math.max(1, minutes) * 60L * 1000L;
        return scheduleAlarm(label, delayMillis);
    }

    /**
     * Internal scheduler by delay (millis). Returns id.
     */
    private int scheduleAlarm(String label, long delayMillis) {
        int id = idCounter.getAndIncrement();
        LocalDateTime targetTime = LocalDateTime.now().plusNanos(delayMillis * 1_000_000L);

        AlarmEntry entry = new AlarmEntry(id, label, targetTime);
        alarms.put(id, entry);

        ScheduledFuture<?> future = scheduler.schedule(() -> {
            // remove from maps when fired
            alarms.remove(id);
            futures.remove(id);
            if (listener != null) {
                listener.onAlarm(id, "Alarm: " + label, "Buddy Reminder: " + label);
            }
        }, delayMillis, TimeUnit.MILLISECONDS);

        futures.put(id, future);
        return id;
    }

    /**
     * Cancel an alarm by id. Returns true if cancelled.
     */
    public boolean cancelAlarm(int alarmId) {
        ScheduledFuture<?> f = futures.remove(alarmId);
        alarms.remove(alarmId);
        if (f != null) {
            boolean cancelled = f.cancel(false);
            return cancelled;
        }
        return false;
    }

    /**
     * List current pending alarms.
     */
    public List<AlarmEntry> getAlarms() {
        return new ArrayList<>(alarms.values());
    }

    /**
     * AlarmEntry - public small data container.
     */
    public static class AlarmEntry {
        private final int id;
        private final String label;
        private final LocalDateTime targetTime;

        public AlarmEntry(int id, String label, LocalDateTime targetTime) {
            this.id = id;
            this.label = label;
            this.targetTime = targetTime;
        }

        public int getId() { return id; }
        public String getLabel() { return label; }
        public LocalDateTime getTargetTime() { return targetTime; }

        @Override
        public String toString() {
            return id + " - " + label + " @ " + targetTime.toLocalTime().withSecond(0).withNano(0).toString();
        }
    }

    /**
     * Shutdown scheduler (call on app exit if needed).
     */
    public void shutdown() {
        scheduler.shutdownNow();
    }
}
