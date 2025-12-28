package buddy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * NotesManager - simple notes storage with id,title,content
 */
public class NotesManager {

    public static class Note {
        private final int id;
        private final String title;
        private final String content;

        public Note(int id, String title, String content) {
            this.id = id;
            this.title = title;
            this.content = content;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getContent() { return content; }

        @Override
        public String toString() {
            // short preview for list
            String preview = content.length() > 40 ? content.substring(0, 40) + "..." : content;
            return id + " - " + title + " : " + preview;
        }
    }

    private final List<Note> notes = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    public int addNote(String title, String content) {
        int id = idCounter.getAndIncrement();
        synchronized (notes) {
            notes.add(new Note(id, title, content));
        }
        return id;
    }

    public boolean removeNote(int id) {
        synchronized (notes) {
            Iterator<Note> it = notes.iterator();
            while (it.hasNext()) {
                if (it.next().getId() == id) {
                    it.remove();
                    return true;
                }
            }
            return false;
        }
    }

    public List<Note> getNotes() {
        synchronized (notes) {
            return new ArrayList<>(notes);
        }
    }
}
