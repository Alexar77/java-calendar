import java.time.Duration;
import java.time.LocalDateTime;

public class Appointment extends Event {
    public Appointment(String title,String description, LocalDateTime startDate, LocalDateTime endDate, String uid) {
        super(title, description, startDate, endDate, uid);
    }
    
    public Duration getDuration() { //Duration is the time between the start and end date, also after an edit.
        return Duration.between(getStartDate(), getEndDate());
    }

    @Override
    public String toString() {
        return "Title: " + getTitle() + "\n" +
                "Description: " + getDescription() + "\n" +
                "Start date: " + GeneralFunctions.localDateTimeFormatter(getStartDate()) + "\n" +
                "End date: " + GeneralFunctions.localDateTimeFormatter(getEndDate()) + "\n" +
                "Duration: " + getDuration().toMinutes() + " minutes" + "\n";
    }
}
