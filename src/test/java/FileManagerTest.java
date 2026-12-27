import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.LinkedList;

import static org.junit.jupiter.api.Assertions.*;

class FileManagerTest {
    @TempDir
    Path folder;

    private File calendarFile(String... components) throws Exception {
        String text = "BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//test//EN\r\nCALSCALE:GREGORIAN\r\n"
                + String.join("", components) + "END:VCALENDAR\r\n";
        return Files.writeString(folder.resolve("test.ics"), text).toFile();
    }

    private static String component(String type, String... lines) {
        return "BEGIN:" + type + "\r\n" + String.join("\r\n", lines) + "\r\nEND:" + type + "\r\n";
    }

    private static Appointment appointment(String title, LocalDateTime start, int minutes) {
        return new Appointment(title, "description", start, start.plusMinutes(minutes), "uid-" + title);
    }

    @Test
    void newFileKeepsAppointmentsAndTasks() throws Exception {
        CalendarManager calendar = new CalendarManager(folder.resolve("new.ics").toFile());
        LocalDateTime start = LocalDateTime.of(2024, 1, 15, 18, 30);
        calendar.addEvent(appointment("Γιατρός, 2ος όροφος; test", start, 45));
        calendar.addEvent(new Task("Homework", "Exercise 3", start.plusDays(2), true, "uid-task"));

        LinkedList<Event> events = new CalendarManager(calendar.getFile()).getAllEvents();
        assertEquals(2, events.size());
        Appointment first = (Appointment) events.get(0);
        assertEquals("Γιατρός, 2ος όροφος; test", first.getTitle());
        assertEquals(start, first.getStartDate());
        assertEquals(45, first.getDuration().toMinutes());
        assertTrue(((Task) events.get(1)).getCompleted());
        assertEquals(start.plusDays(2), events.get(1).getEndDate());
    }

    @Test
    void editingKeepsTheRestOfTheEvent() throws Exception {
        File file = calendarFile(component("VEVENT", "DTSTAMP:20240110T143750Z", "UID:a1", "SUMMARY:Old",
                "DESCRIPTION:d", "DTSTART:20240115T100000", "DURATION:PT1H", "LOCATION:Room 5", "RRULE:FREQ=WEEKLY"));
        CalendarManager calendar = new CalendarManager(file);
        Event event = calendar.getAllEvents().get(0);
        event.setTitle("New");
        calendar.editEvent(event);

        String text = Files.readString(file.toPath());
        assertTrue(text.contains("SUMMARY:New"));
        assertTrue(text.contains("LOCATION:Room 5"), text);
        assertTrue(text.contains("RRULE:FREQ=WEEKLY"), text);
        assertFalse(text.contains("DURATION"), text);
        assertEquals(60, ((Appointment) new CalendarManager(file).getAllEvents().get(0)).getDuration().toMinutes());
    }

    @Test
    void durationFollowsTheNewDates() {
        Appointment appointment = appointment("a", LocalDateTime.of(2024, 1, 15, 10, 0), 60);
        appointment.setEndDate(LocalDateTime.of(2024, 1, 15, 10, 30));
        assertEquals(30, appointment.getDuration().toMinutes());
        assertTrue(appointment.toString().contains("Duration: 30 minutes"));
    }

    @Test
    void readsDateTimeWrittenWithItsValueType() throws Exception {
        File file = calendarFile(
                component("VEVENT", "UID:a1", "SUMMARY:Typed", "DESCRIPTION:d",
                        "DTSTART;VALUE=DATE-TIME:20240115T100000", "DTEND;VALUE=DATE-TIME:20240115T110000"),
                component("VEVENT", "UID:a2", "SUMMARY:All day", "DESCRIPTION:d", "DTSTART;VALUE=DATE:20240116"));
        LinkedList<Event> events = new CalendarManager(file).getAllEvents();
        assertEquals(1, events.size());
        assertEquals("Typed", events.get(0).getTitle());
    }

    @Test
    void formRejectsWhatWouldBreakTheFile() {
        LocalDateTime date = LocalDateTime.of(2024, 1, 15, 10, 0);
        assertTrue(FrameFunctions.validateFields("Appointment", "t", "d", "30", date));
        assertTrue(FrameFunctions.validateFields("Task", "t", "d", null, date));
        assertFalse(FrameFunctions.validateFields("Appointment", "t", "d", "0", date));
        assertFalse(FrameFunctions.validateFields("Appointment", "t", "d", "-30", date));
        assertFalse(FrameFunctions.validateFields("Appointment", "t", "d", "x", date));
        assertFalse(FrameFunctions.validateFields("Task", "   ", "d", null, date));
        assertFalse(FrameFunctions.validateFields("Task", "t", "d", null, null));
    }

    @Test
    void failedSaveLeavesTheFileAsItWas() throws Exception {
        CalendarManager calendar = new CalendarManager(calendarFile(component("VEVENT", "DTSTAMP:20240110T143750Z",
                "UID:a1", "SUMMARY:Keep me", "DESCRIPTION:d", "DTSTART:20240115T100000", "DTEND:20240115T110000")));
        String before = Files.readString(calendar.getFile().toPath());
        LocalDateTime start = LocalDateTime.of(2024, 1, 15, 10, 0);
        assertThrows(Exception.class, () -> calendar.addEvent(new Event("t", "d", start, start.plusHours(1), "x")));
        assertEquals(before, Files.readString(calendar.getFile().toPath()));
        assertEquals(1, calendar.getAllEvents().size());
    }

    @Test
    void filtersUseTheDueDateOfTasks() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 15, 10, 0);
        LinkedList<Event> events = new LinkedList<>();
        events.add(appointment("later", now.plusHours(3), 60));
        events.add(new Task("soon", "d", now.plusHours(1), "t1"));
        events.add(appointment("yesterday", now.minusDays(1), 60));
        LinkedList<Event> today = GeneralFunctions.getEventsBetween(now, now.withHour(23).withMinute(59), true, events);
        assertEquals(2, today.size());
        assertEquals("soon", today.get(0).getTitle());
    }
}
