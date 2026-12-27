import java.time.LocalDateTime;

public class Event {

    private String title;
    private String description;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String uid;
    private boolean notified = false;

    public Event(String t, String d, LocalDateTime s, LocalDateTime e, String uid) {
        setTitle(t);
        setDescription(d);
        setStartDate(s);
        setEndDate(e);
        setUid(uid);
    }

    public Event() { //For default constructor
    }

    public String getTitle() {
        return title;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUid() {
        return uid;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null) {
            throw new IllegalArgumentException("Description cannot be null");
        }
        this.description = description;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime date) {
        this.startDate = date;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime date) {
        this.endDate = date;
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    public boolean hasNotified() {
        return this.notified;
    }

    public String getType() {
        if (this instanceof Appointment) {
            return "Appointment";
        } else if (this instanceof Task) {
            return "Task";
        } else {
            return "Event";
        }
    }
}
