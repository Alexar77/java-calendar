import net.fortuna.ical4j.util.RandomUidGenerator;
import net.fortuna.ical4j.util.UidGenerator;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static java.lang.Integer.parseInt;

public class CreateEventPanel extends JPanel implements DateTimePickerCallback {
    private ArrayList<JTextField> fields = new ArrayList<>();
    private JLabel dateLabel;
    private JButton dateButton;
    private JCheckBox completedCheckBox;
    private JComboBox<String> eventTypeComboBox;
    private LocalDateTime selectedDateTime = null;
    UidGenerator uidGenerator = new RandomUidGenerator();

    private ArrayList<CalendarManager> selectedCalendars;

    private enum FieldType { // to reference the fields ArrayList
        TITLE, DESCRIPTION, DURATION
    }

    public CreateEventPanel(ArrayList<CalendarManager> selectedCalendars) {
        setLayout(new GridLayout(0, 2));
        setPreferredSize(new Dimension(500, 300));
        this.selectedCalendars = selectedCalendars;

        add(new JLabel("Event Type:"));
        eventTypeComboBox = new JComboBox<>(new String[]{"Appointment", "Task"});

        eventTypeComboBox.addActionListener(e -> {
            // Implement the method to show the appropriate fields for the selected event type and reset all fields
            int selectedEventIndex = eventTypeComboBox.getSelectedIndex();
            showAppointmentOrTaskDetails(fields.get(FieldType.DURATION.ordinal()), completedCheckBox, dateLabel, selectedEventIndex == 0);
            clearAllFields(fields, dateButton);
            this.selectedDateTime = null;
        });
        add(eventTypeComboBox);

        add(new JLabel("Title:"));
        fields.add(createField());
        add(fields.get(0));

        add(new JLabel("Description:"));
        fields.add(createField());
        add(fields.get(1));

        dateLabel = new JLabel("Start Date:");
        add(dateLabel);
        dateButton = new JButton("Select Date...");
        dateButton.setBackground(Color.DARK_GRAY);
        dateButton.setForeground(Color.WHITE);
        add(dateButton);

        dateButton.addActionListener(e -> {
            FrameFunctions.createDateTimePickerWindow(this, dateButton);
            dateButton.setEnabled(false);
            dateButton.setText("Choosing...");
        });

        add(new JLabel("Duration (minutes):"));
        fields.add(createField());
        add(fields.get(2));

        add(new JLabel("Completed:"));
        completedCheckBox = new JCheckBox();
        completedCheckBox.setBackground(Color.lightGray);
        completedCheckBox.setForeground(Color.WHITE);
        completedCheckBox.setHorizontalAlignment(JCheckBox.CENTER);
        add(completedCheckBox);

        JButton createEventButton = new JButton("Create Event");
        createEventButton.addActionListener(e -> {
            CalendarManager calendar = checkSelectedCalendars();
            if (calendar == null) return;

            String title = fields.get(FieldType.TITLE.ordinal()).getText();
            String description = fields.get(FieldType.DESCRIPTION.ordinal()).getText();
            String duration = fields.get(FieldType.DURATION.ordinal()).getText();
            String eventType = (eventTypeComboBox.getSelectedIndex() == 0) ? "Appointment" : "Task";

            if (!FrameFunctions.validateFields(eventType, title, description, duration, selectedDateTime)) {
                JOptionPane.showMessageDialog(this, "Please fill all fields with valid data", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (eventType.equals("Appointment")) {
                createAppointment(calendar, title, description, selectedDateTime, parseInt(duration));
            } else {
                createTask(calendar, title, description, selectedDateTime, completedCheckBox.isSelected());
            }
            clearAllFields(fields, dateButton);
            selectedDateTime = null;
        });

        add(createEventButton);
        setBackground(Color.LIGHT_GRAY);

        showAppointmentDetails(fields.get(2), completedCheckBox, dateLabel); // default to appointment
    }

    private void createAppointment(CalendarManager calendar, String title, String description, LocalDateTime selectedDateTime, int duration) {
        LocalDateTime endDateTime = selectedDateTime.plusMinutes(duration);
        String uid = uidGenerator.generateUid().getValue();
        Appointment appointment = new Appointment(title, description, selectedDateTime, endDateTime, uid);
        try {
            calendar.addEvent(appointment);
            JOptionPane.showMessageDialog(this, "Appointment created successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createTask(CalendarManager calendar, String title, String description, LocalDateTime selectedDateTime, boolean completed) {
        String uid = uidGenerator.generateUid().getValue();
        Task task = new Task(title, description, selectedDateTime, completed, uid);
        try {
            calendar.addEvent(task);
            JOptionPane.showMessageDialog(this, "Task created successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private CalendarManager checkSelectedCalendars() {
        if (selectedCalendars.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No selected calendars found to add the event, please contact the developers.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return selectedCalendars.get(0);
    }

    @Override
    public void updateDateTime(LocalDateTime selectedDateTime, JButton dateButton) {
        this.selectedDateTime = selectedDateTime;
        dateButton.setText(GeneralFunctions.localDateTimeFormatter(selectedDateTime));
        dateButton.setEnabled(true);
    }

    public static JTextField createField() {
        JTextField field = new JTextField();
        field.setBackground(Color.DARK_GRAY);
        field.setForeground(Color.WHITE);
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }

    private static void showAppointmentOrTaskDetails(JTextField durationField, JCheckBox completedCheckBox, JLabel dateLabel, boolean isAppointment) {
        if (isAppointment) {
            showAppointmentDetails(durationField, completedCheckBox, dateLabel);
        } else {
            showTaskDetails(durationField, completedCheckBox, dateLabel);
        }
    }

    private static void showAppointmentDetails(JTextField durationField, JCheckBox completedCheckBox, JLabel dateLabel) {
        durationField.setVisible(true);
        completedCheckBox.setVisible(false);
        dateLabel.setText("Start Date:");
    }

    private static void showTaskDetails(JTextField durationField, JCheckBox completedCheckBox, JLabel dateLabel) {
        durationField.setVisible(false);
        completedCheckBox.setVisible(true);
        dateLabel.setText("Due Date:");
    }

    private static void clearAllFields(ArrayList<JTextField> fields, JButton dateButton) {
        for (JTextField field : fields) {
            field.setText("");
        }
        dateButton.setText("Select Date...");
    }
}