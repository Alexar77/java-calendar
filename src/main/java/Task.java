import java.time.LocalDateTime;
public class Task extends Event {
    boolean completed;

    public Task(String title, String description, LocalDateTime enddate, String uid) {
        super(title, description, null, enddate, uid); //Because a task does not have a start date.
        setUncompleted(); //Because by default, a task is not completed.
    }

    public Task(String title, String description, LocalDateTime enddate, boolean completed, String uid) {
        super(title, description, null, enddate, uid); //Because a task does not have a start date.
        if (completed) {
            setCompleted();
        } else {
            setUncompleted();
        }
    }

    public void setCompleted() {
        this.completed = true;
    }
    public void setUncompleted() {
        this.completed = false;
    }
    public boolean getCompleted() {
        return completed;
    }

    @Override
    public String toString() {
        return "Title: " + getTitle() + "\n" +
                "Description: " + getDescription() + "\n" +
                "Due date: " + GeneralFunctions.localDateTimeFormatter(getEndDate()) + "\n" +
                "Status: " + (completed ? "Completed" : "Not completed") + "\n";
    }
}
