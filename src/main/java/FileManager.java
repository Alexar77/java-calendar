import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.*;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.component.VToDo;
import net.fortuna.ical4j.model.property.*;
import net.fortuna.ical4j.model.Date;
import net.fortuna.ical4j.util.FixedUidGenerator;
import net.fortuna.ical4j.util.UidGenerator;

import java.io.*;
import java.nio.file.Files;
import java.security.InvalidParameterException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TimeZone;

public class FileManager {
    private static DateTime convertToIcalDateTime(LocalDateTime localDateTime) {
        // Use the system default timezone
        TimeZone timeZone = TimeZone.getDefault();

        // Convert LocalDateTime to DateTime with the system default timezone
        return new DateTime(localDateTime.atZone(timeZone.toZoneId()).toInstant().toEpochMilli());
    }

    //An indeed useful method to check if the start date is before the end date, so the program doesn't crash
    private static boolean isStartDateBeforeEndDate(Date startDate, Date endDate) {
        return startDate.compareTo(endDate) < 0;
    }

    private static boolean isDateOnly(Date date) {
        // ical4j uses its DateTime class when the date also has a time
        return !(date instanceof DateTime);
    }

    // This method converts an ical4j Date to our LocalDateTime type
    private static LocalDateTime convertIcalDateToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private static void validateIcalEvent(VEvent event) {
        if (event.getStartDate() == null || event.getSummary() == null || event.getDescription() == null || event.getUid() == null) {
            throw new NoSuchElementException("Make sure that the events have a start date, a summary, a description and uid.");
        }
        if (event.getEndDate() != null && !isStartDateBeforeEndDate(event.getStartDate().getDate(), event.getEndDate().getDate())) {
            throw new NoSuchElementException("Start date is after end date.");
        }
    }

    private static void validateIcalTask(VToDo task) {
        if (task.getDue() == null || task.getSummary() == null || task.getDescription() == null || task.getStatus() == null || task.getUid() == null) {
            throw new NoSuchElementException("Make sure that the tasks have a due date, a summary, a description, a status and uid.");
        }
    }

    public static LinkedList<Event> getFileEvents(File file) throws Exception {
        LinkedList<Event> events = new LinkedList<>();

        if (!file.exists()) { //The file wasn't already existed, so we create a fresh one with an empty calendar
            Calendar calendar = new Calendar(); //We also add the default properties of the calendar
            calendar.getProperties().add(new ProdId("-//java calendar project//EN"));
            calendar.getProperties().add(Version.VERSION_2_0);
            calendar.getProperties().add(CalScale.GREGORIAN);
            outputCalendarToFile(calendar, file); //We write the calendar to the file
        }

        //we are using a try-catch statement to open the file, read it, and print possible errors
        try (InputStream icsFile = new FileInputStream(file)) {
            CalendarBuilder builder = new CalendarBuilder(); //we make a new calendar builder from the library
            Calendar calendar = builder.build(icsFile);

            for (Object component : calendar.getComponents()) { //we iterate through the components of the calendar to take the information we want
                if (component instanceof VEvent icalEvent) {
                    validateIcalEvent(icalEvent); //We check if the event has all the required properties
                    //Here we are converting the ical4j Date type to our LocalDateTime type
                    LocalDateTime localStartDate = convertIcalDateToLocalDateTime(icalEvent.getStartDate().getDate());
                    if (!isDateOnly(icalEvent.getStartDate().getDate())) { //If the event has a time component, or a duration, we set it as an appointment. Otherwise, we ignore the event.
                        Appointment apt;

                        if (icalEvent.getEndDate() != null) { //If the event has an end date, we set it as an appointment
                            LocalDateTime localEndDate = convertIcalDateToLocalDateTime(icalEvent.getEndDate().getDate());
                            apt = new Appointment(icalEvent.getSummary().getValue(), icalEvent.getDescription().getValue(), localStartDate, localEndDate, fixUidString(icalEvent.getUid().toString()));
                        } else { //We could also check if there is a duration, but ical4j calculates the end date from the start date and the duration.
                            continue; //If the event has no end date, and no duration, we skip it, because we only care about appointments;
                        }

                        events.add(apt); //We add the appointment to the list of events
                    }
                } else if (component instanceof VToDo icalTask) { //VToDo is for our tasks
                    validateIcalTask(icalTask); //We check if the task has all the required properties
                    //Here we are converting the ical4j Date type to our LocalDateTime type
                    LocalDateTime localDueDate = convertIcalDateToLocalDateTime(icalTask.getDue().getDate());

                    Task task = new Task(icalTask.getSummary().getValue(), icalTask.getDescription().getValue(), localDueDate, fixUidString(icalTask.getUid().toString()));
                    if (icalTask.getStatus().getValue().equals("COMPLETED")) { //A check to see if the task is completed or not
                        task.setCompleted();
                    } else {
                        task.setUncompleted();
                    }
                    events.add(task); //We add the task to the list of events
                }
            }
            return events;
        } catch (Exception e) { //In case of an error, we print it and check what went wrong
            if (e instanceof NoSuchElementException) {
                throw new InvalidParameterException("Invalid event found in the file. " + e.getMessage());
            } else {
                throw new Exception(e.getMessage());
            }
        }
    }

    public static void addEventOnFile(Event event, File outputFile) throws Exception { //This method adds an event to the ical file
        try {
            //checking if the file exists
            if (!outputFile.exists()) {
                throw new FileNotFoundException("The file was not found.");
            }

            FileInputStream fin = new FileInputStream(outputFile);

            //we rebuilt the calendar from the file, so we can add the new event
            CalendarBuilder builder = new CalendarBuilder();
            Calendar calendar = builder.build(fin);
            fin.close();

            //If the event is a task, we create a new VToDo object, otherwise we create a new VEvent object for appointments
            if (event instanceof Task) {
                calendar.getComponents().add(createIcalTask(event)); //add the new task to the calendar
            } else if (event instanceof Appointment) {
                calendar.getComponents().add(createIcalEvent(event)); // Add the new event to the calendar
            } else {
                throw new IllegalArgumentException("An error has occurred, only tasks and appointments are supported to add to the file.");
            }

            // Write the updated calendar back to the file
            outputCalendarToFile(calendar, outputFile);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public static void editEventOnFile(Event event, File outputFile) throws Exception { //This method edits an event on the ical file
        try {
            //checking if the file exists
            if (!outputFile.exists()) {
                throw new FileNotFoundException("The file was not found.");
            }
            FileInputStream fin = new FileInputStream(outputFile);

            //we rebuilt the calendar from the file, so we can add the new event
            CalendarBuilder builder = new CalendarBuilder();
            Calendar calendar = builder.build(fin);
            fin.close();

            Component editEventComponent = null;
            for (Component icalComp : calendar.getComponents()) {
                String icalUid;
                if (icalComp.getProperties().getProperty(Property.UID) != null) { // Because some components don't have a UID, like VFREEBUSY or so.
                    icalUid = fixUidString(icalComp.getProperties().getProperty(Property.UID).toString()); // we need to remove the "UID:" part from the string, because the UID is stored like this in the file
                } else {
                    continue;
                }
                if (icalUid.equals(event.getUid())) { // if the uid of the event to edit matches the uid of the event in the file, we found the event to edit
                    editEventComponent = icalComp;
                    break;
                }
            }
            if (editEventComponent == null) {
                throw new InvalidParameterException("The event to edit was not found in the file.");
            }

            Component newComponent;
            if (event instanceof Task) {
                newComponent = createIcalTask(event);
            } else if (event instanceof Appointment) {
                newComponent = createIcalEvent(event);
            } else {
                throw new IllegalArgumentException("An error has occurred, only tasks and appointments are supported to edit on the file.");
            }
            replaceProperties(editEventComponent, newComponent);

            outputCalendarToFile(calendar, outputFile);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    //Only the properties that our program edits are replaced. The others (location, repeat rule etc.) stay in the file.
    private static void replaceProperties(Component oldComponent, Component newComponent) {
        for (Property property : newComponent.getProperties()) {
            oldComponent.getProperties().removeAll(oldComponent.getProperties(property.getName()));
        }
        //The new end or due date replaces the duration, an event can't have both
        oldComponent.getProperties().removeAll(oldComponent.getProperties(Property.DURATION));
        oldComponent.getProperties().addAll(newComponent.getProperties());
    }

    private static VToDo createIcalTask(Event event) {
        VToDo newTask = new VToDo(); //The end date in the case of a task is the deadline
        newTask.getProperties().add(new Summary(event.getTitle()));
        newTask.getProperties().add(new Due(convertToIcalDateTime(event.getEndDate())));
        newTask.getProperties().add(new Description(event.getDescription()));
        String status;

        if (((Task) event).getCompleted()) { //If the task is completed, we set the status to completed, otherwise we set it to in-process
            status = "COMPLETED";
        } else {
            status = "IN-PROCESS";
        }

        newTask.getProperties().add(new Uid(event.getUid())); //We set the UID of the task
        newTask.getProperties().add(new Status(status));
        return newTask;
    }

    private static VEvent createIcalEvent(Event event) {
        VEvent newEvent;
        //We set the properties of the new appointment
        newEvent = new VEvent(convertToIcalDateTime(event.getStartDate()),
                convertToIcalDateTime(event.getEndDate()),
                event.getTitle());

        // Generate a UID for the event
        newEvent.getProperties().add(new Uid(event.getUid())); //We set the UID of the appointment
        newEvent.getProperties().add(new Description(event.getDescription()));
        return newEvent;
    }

    //We use this method to write the calendar to the ical file
    private static void outputCalendarToFile(Calendar calendar, File outputFile) {
        try {
            CalendarOutputter outputter = new CalendarOutputter();
            outputter.setValidating(false);
            ByteArrayOutputStream content = new ByteArrayOutputStream(); //we prepare everything first, so an error can't leave a half-written file
            outputter.output(calendar, content);
            Files.write(outputFile.toPath(), content.toByteArray());
        } catch (IOException e) {
            throw new InvalidParameterException("An error occurred while writing the file.");
        }
    }

    private static String fixUidString(String uid) { //The UID is stored like this in the file: UID:1234567890 and adds and a \n char at the end, but we only need the number, so we remove the "UID:" part and trim the string
        return uid.substring("UID:".length()).trim();
    }
}
