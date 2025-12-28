package buddy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InfoActions {

    public static String getTime() {
        LocalDateTime now = LocalDateTime.now();
        return "The time is " + now.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public static String getDate() {
        LocalDateTime now = LocalDateTime.now();
        return "Today's date is " + now.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"));
    }
}
