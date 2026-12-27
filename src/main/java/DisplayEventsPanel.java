import gr.hua.dit.oop2.calendar.TimeEvent;
import gr.hua.dit.oop2.calendar.TimeListener;
import gr.hua.dit.oop2.calendar.TimeService;
import gr.hua.dit.oop2.calendar.TimeTeller;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedList;

public class DisplayEventsPanel extends JPanel implements TimeListener, CalendarFilesEditingCallback {
    private JScrollPane scrollPane;
    private JButton refreshButton;
    private JButton manageCalendarsButton;
    private ArrayList<CalendarManager> allLoadedCalendars;
    private ArrayList<CalendarManager> selectedCalendars;
    private static boolean calendarsFilesEditing = false; // we want to prevent the user from editing the calendars files and doing other actions at the same time

    public DisplayEventsPanel(ArrayList<CalendarManager> allLoadedCalendars, ArrayList<CalendarManager> selectedCalendars) {
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));
        setPreferredSize(new Dimension(450, 370));
        setBackground(Color.lightGray);
        this.allLoadedCalendars = allLoadedCalendars;
        this.selectedCalendars = selectedCalendars;

        try {
            TimeTeller teller = TimeService.getTeller();
            teller.addTimeListener(this);

            JPanel filtersPanel = new JPanel();
            filtersPanel.setLayout(new FlowLayout());
            filtersPanel.add(new JLabel("Select filter for events:"));

            JComboBox<String> filterComboBox = new JComboBox<>(new String[]{"All", "Day", "Week", "Month", "Past day", "Past week", "Past month", "Todo", "Due"});
            filterComboBox.addActionListener(e -> {
                String selectedFilter = (String) filterComboBox.getSelectedItem();
                if (selectedFilter == null) {
                    JOptionPane.showMessageDialog(this, "Error getting selected filter", "Error", JOptionPane.ERROR_MESSAGE);
                    return; // in case something goes wrong
                }
                updateEvents(selectedFilter);
            });
            filtersPanel.add(filterComboBox);

            manageCalendarsButton = new JButton("Manage calendars");
            manageCalendarsButton.addActionListener(e -> {
                if (EditEventWindow.isWindowOpen()) {
                    JOptionPane.showMessageDialog(this, "You can't edit the calendars files while you're editing an event.\nPlease close side actions!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                manageCalendarsButton.setEnabled(false);
                calendarsFilesEditing = true;
                FrameFunctions.createCalendarsSelectorWindow(allLoadedCalendars, selectedCalendars, refreshButton, this);
            });
            filtersPanel.add(manageCalendarsButton);
            add(filtersPanel);

            // Initialize the scroll pane and the list
            JList<String> myList = new JList<>(new DefaultListModel<>());
            scrollPane = new JScrollPane(myList);
            scrollPane.setPreferredSize(new Dimension(400, 250));
            add(scrollPane);

            refreshButton = new JButton("Refresh");
            refreshButton.addActionListener(e -> {
                String selectedFilter = (String) filterComboBox.getSelectedItem();
                if (selectedFilter == null) {
                    JOptionPane.showMessageDialog(this, "Error getting selected filter", "Error", JOptionPane.ERROR_MESSAGE);
                    return; // in case something goes wrong
                }
                updateEvents(selectedFilter); // to refresh in case an event was added/modified
            });
            add(refreshButton);
            updateEvents("All");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void updateEvents(String filter) {
        EventsDisplayManager eventsDisplayManager = new EventsDisplayManager(TimeService.getTeller().now(), selectedCalendars, scrollPane);
        switch (filter) {
            case "All":
                eventsDisplayManager.displayAllEvents();
                break;
            case "Day":
                eventsDisplayManager.displayEventsOfDay();
                break;
            case "Week":
                eventsDisplayManager.displayEventsOfWeek();
                break;
            case "Month":
                eventsDisplayManager.displayEventsOfMonth();
                break;
            case "Past day":
                eventsDisplayManager.displayEventsOfPastDay();
                break;
            case "Past week":
                eventsDisplayManager.displayEventsOfPastWeek();
                break;
            case "Past month":
                eventsDisplayManager.displayEventsOfPastMonth();
                break;
            case "Todo":
                eventsDisplayManager.displayTodoTasks();
                break;
            case "Due":
                eventsDisplayManager.displayDueTasks();
                break;
        }
    }

    @Override
    public void updateCalendarsEditingStatus(boolean status) {
        calendarsFilesEditing = status;
        manageCalendarsButton.setEnabled(!status); // if the user is editing the calendars files, disable the refresh button, else enable it
    }

    public static boolean isCalendarsFilesEditing() { // we want to let other classes know if the user is editing the calendars files, so we prevent the user from doing other actions at the same time
        return calendarsFilesEditing;
    }

    //Reminders implementation
    @Override
    public void timeChanged(TimeEvent timeEvent) {
        SwingUtilities.invokeLater(this::checkReminders); // the timer has its own thread, but windows must be handled by Swing's thread
    }

    private void checkReminders() {
        // Check if the current time is between 0 and 5 minutes before the task's end time or appointment's start time so we can notify the user
        LinkedList<Event> allEvents = new LinkedList<>();
        for (CalendarManager calendar : allLoadedCalendars) {
            allEvents.addAll(calendar.getAllEvents());
        }
        LinkedList<Event> nextMinutesEvents = GeneralFunctions.getEventsBetween(TimeService.getTeller().now(), TimeService.getTeller().now().plusMinutes(5), true, allEvents);
        GeneralFunctions.sortEvents(nextMinutesEvents, true);

        if (!nextMinutesEvents.isEmpty()) {
            for (Event eventToNotify : nextMinutesEvents) {
                notifyUser(eventToNotify);
            }
        }
    }

    private void notifyUser(Event event) {
        if (event.hasNotified()) return; // If the user has already been notified, don't notify them again
        if (event instanceof Task && ((Task) event).getCompleted()) return; // A completed task needs no reminder

        event.setNotified(true);
        if (event instanceof Task) {
            JOptionPane.showMessageDialog(null, "Reminder: Task \"" + event.getTitle() + "\" - Due: " + GeneralFunctions.localDateTimeFormatter(event.getEndDate()), "Reminder", JOptionPane.INFORMATION_MESSAGE);
        } else if (event instanceof Appointment) {
            JOptionPane.showMessageDialog(null, "Reminder: Appointment \"" + event.getTitle() + "\" - Starting at: " + GeneralFunctions.localDateTimeFormatter(event.getStartDate()), "Reminder", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}