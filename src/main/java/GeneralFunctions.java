import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;

//A class that contains general functions that are used in multiple classes, from printing to formatting and validating.
public class GeneralFunctions {
    public static String localDateTimeFormatter(LocalDateTime localDateT) { //Formats a LocalDateTime object to a string.
        // Create a DateTimeFormatter
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        // Format LocalDateTime to String
        return localDateT.format(formatter);
    }

    public static LinkedList<Event> getEventsFromMultipleCalendars(ArrayList<CalendarManager> calendars) {
        LinkedList<Event> allEvents = new LinkedList<>();

        for (CalendarManager calendar : calendars) {
            allEvents.addAll(calendar.getAllEvents());
        }

        return allEvents;
    }

    // Get the events between two timestamps, useful for displaying events in a certain time range.
    public static LinkedList<Event> getEventsBetween(LocalDateTime start, LocalDateTime end, boolean futureEvents, LinkedList<Event> allEvents) {
        LinkedList<Event> eventsBetween = new LinkedList<>();

        for (Event event : allEvents) {
            LocalDateTime date;

            if (event instanceof Task) {
                date = event.getEndDate(); //We want to check the due date for tasks, which is the end date.
            } else {
                date = event.getStartDate(); //For other events, we want to check just the start date.
            }

            // Check if the event is within the specified range
            if (date.isEqual(start) || (date.isAfter(start) && date.isBefore(end))) {
                eventsBetween.add(event);
            }
        }

        GeneralFunctions.sortEvents(eventsBetween, futureEvents);
        return eventsBetween;
    }

    // Sort the events by their start date or due date, depending on the event type.
    public static void sortEvents(LinkedList<Event> eventsToSort, boolean futureEvents) {
        eventsToSort.sort((e1, e2) -> {
            LocalDateTime date1;
            LocalDateTime date2;

            if (e1 instanceof Task) {
                date1 = e1.getEndDate();
            } else {
                date1 = e1.getStartDate();
            }

            if (e2 instanceof Task) {
                date2 = e2.getEndDate();
            } else {
                date2 = e2.getStartDate();
            }

            return futureEvents ? date1.compareTo(date2) : date2.compareTo(date1); //If we want to sort by future events, we sort ascending, else we sort descending.
        });
    }
}
