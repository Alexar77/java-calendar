import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;

public class EventsDisplayManager {
    private LocalDateTime nowTime;
    private ArrayList<CalendarManager> calendars;
    private LinkedList<Event> allEvents;
    private JScrollPane scrollPane;

    public EventsDisplayManager(LocalDateTime nowTime, ArrayList<CalendarManager> calendars, JScrollPane scrollPane) {
        this.nowTime = nowTime;
        this.calendars = calendars;
        this.allEvents = GeneralFunctions.getEventsFromMultipleCalendars(calendars);
        this.scrollPane = scrollPane;
    }

    public void displayAllEvents() {
        LinkedList<Event> allEvents = new LinkedList<>(this.allEvents);
        GeneralFunctions.sortEvents(allEvents, false);
        printEvents(allEvents);
    }

    public void displayEventsOfDay() {
        LocalDateTime endOfDay = nowTime.withHour(23).withMinute(59).withSecond(59);
        LinkedList<Event> eventsOfDay = GeneralFunctions.getEventsBetween(nowTime, endOfDay, true, allEvents);
        printEvents(eventsOfDay);
    }

    public void displayEventsOfPastDay() {
        LocalDateTime startOfDay = nowTime.withHour(0).withMinute(0).withSecond(0);
        LinkedList<Event> eventsOfPastDay = GeneralFunctions.getEventsBetween(startOfDay, nowTime, false, allEvents);
        printEvents(eventsOfPastDay);
    }

    public void displayEventsOfWeek() {
        LocalDateTime endOfWeek = nowTime.with(DayOfWeek.SUNDAY).withHour(23).withMinute(59).withSecond(59);
        LinkedList<Event> eventsOfWeek = GeneralFunctions.getEventsBetween(nowTime, endOfWeek, true, allEvents);
        printEvents(eventsOfWeek);
    }

    public void displayEventsOfPastWeek() {
        LocalDateTime startOfWeek = nowTime.with(DayOfWeek.MONDAY).withHour(0).withMinute(0).withSecond(0);
        LinkedList<Event> eventsOfWeek = GeneralFunctions.getEventsBetween(startOfWeek, nowTime, false, allEvents);
        printEvents(eventsOfWeek);
    }

    public void displayEventsOfMonth() {
        LocalDateTime endOfMonth = nowTime.withDayOfMonth(nowTime.toLocalDate().lengthOfMonth()).withHour(23).withMinute(59).withSecond(59);
        LinkedList<Event> eventsOfMonth = GeneralFunctions.getEventsBetween(nowTime, endOfMonth, true, allEvents);
        printEvents(eventsOfMonth);
    }

    public void displayEventsOfPastMonth() {
        LocalDateTime startOfMonth = nowTime.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LinkedList<Event> eventsOfMonth = GeneralFunctions.getEventsBetween(startOfMonth, nowTime, false, allEvents);
        printEvents(eventsOfMonth);
    }

    public void displayTodoTasks() {
        LinkedList<Event> todoTasks = new LinkedList<>();

        for (Event event : allEvents) {
            if (event instanceof Task) {
                if (!((Task) event).getCompleted() && event.getEndDate().isAfter(nowTime)) { //To display only the tasks that are not completed and due date hasn't passed
                    todoTasks.add(event);
                }
            }
        }

        GeneralFunctions.sortEvents(todoTasks, true);
        printEvents(todoTasks);
    }

    public void displayDueTasks() {
        LinkedList<Event> dueTasks = new LinkedList<>();

        for (Event event : allEvents) {
            if (event instanceof Task) {
                if (!((Task) event).getCompleted() && event.getEndDate().isBefore(nowTime)) { //To display only the tasks that are not completed and due date has passed
                    dueTasks.add(event);
                }
            }
        }

        GeneralFunctions.sortEvents(dueTasks, false);
        printEvents(dueTasks);
    }

    private void printEvents(LinkedList<Event> events) {
        DefaultListModel<Event> listModel = new DefaultListModel<>();
        for (Event event : events) {
            listModel.addElement(event);
        }

        JList<Event> eventsList = new JList<>(listModel);
        eventsList.setCellRenderer(new CustomCellRenderer());
        eventsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        eventsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && eventsList.getSelectedIndex() != -1) {
                Event selectedEvent = eventsList.getSelectedValue(); // get the selected event
                CalendarManager eventCalendar = findCalendarByEvent(selectedEvent); // find the calendar of the selected event
                String sourceFileName = (eventCalendar == null) ? "Not found" : eventCalendar.getFile().getName(); // get the name of the calendar file of the selected event

                JOptionPane.showMessageDialog(eventsList.getParent(), selectedEvent.toString(), "Source file: " + sourceFileName, JOptionPane.INFORMATION_MESSAGE);
            }
        });

        eventsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    int index = eventsList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        // Double-clicked on an item
                        Event selectedEvent = eventsList.getModel().getElementAt(index);

                        int option = JOptionPane.showConfirmDialog(
                                eventsList.getParent(),  // Replace with the actual parent component (e.g., your JFrame)
                                "Do you want to edit the event \"" + selectedEvent.getTitle() + "\"?",
                                "Confirmation",
                                JOptionPane.YES_NO_OPTION);

                        if (option == JOptionPane.YES_OPTION) {
                            if (DisplayEventsPanel.isCalendarsFilesEditing()) {
                                JOptionPane.showMessageDialog(eventsList.getParent(), "You can't edit an event while editing the calendars files.", "Warning", JOptionPane.WARNING_MESSAGE);
                                return;
                            }
                            if (!(selectedEvent instanceof Task) && !(selectedEvent instanceof Appointment)) {
                                JOptionPane.showMessageDialog(eventsList.getParent(), "The event type is not recognized for editing", "Error", JOptionPane.ERROR_MESSAGE);
                            } else {
                                CalendarManager eventCalendar = findCalendarByEvent(selectedEvent);
                                if (eventCalendar == null) {
                                    JOptionPane.showMessageDialog(eventsList.getParent(), "Sorry, we couldn't find the calendar of the selected event to edit it.", "Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                new EditEventWindow(selectedEvent, eventCalendar, scrollPane.getParent());
                            }
                        }
                    }
                }
            }
        });

        scrollPane.setViewportView(eventsList);
    }

    private CalendarManager findCalendarByEvent(Event event) {
        if (calendars.size() == 1) {
            return calendars.get(0); // if there's only one calendar, return it, to simplify the process
        }
        for (CalendarManager calendar : calendars) {
            if (calendar.getAllEvents().contains(event)) {
                return calendar;
            }
        }
        return null;
    }
}