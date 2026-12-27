import java.io.File;
import java.util.LinkedList;

public class CalendarManager {
    private LinkedList<Event> events;
    File file;

    public CalendarManager(File file) throws Exception {
        setFile(file);
        try {
            this.events = FileManager.getFileEvents(file);
        } catch (Exception e) {
            throw new Exception("Something went wrong while reading the file: " + e.getMessage());
        }
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file)  {
        this.file = file;
    }

    public void addEvent(Event event) throws Exception {
        try {
            FileManager.addEventOnFile(event, file);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
        events.add(event);
    }

    public void editEvent(Event event) throws Exception { //we actually only edit the event on the file, because the event is already edited in the GUI
        try {
            FileManager.editEventOnFile(event, file);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public LinkedList<Event> getAllEvents() {
        return events;
    }
}