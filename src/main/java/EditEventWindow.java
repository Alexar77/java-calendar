import gr.hua.dit.oop2.calendar.TimeService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static java.lang.Integer.parseInt;

public class EditEventWindow extends JFrame implements DateTimePickerCallback {
    private LocalDateTime selectedDateTime;
    private ArrayList<JTextField> fields = new ArrayList<>();
    private JLabel dateLabel;
    private JButton dateButton;
    private JCheckBox completedCheckBox;

    private static boolean isWindowOpen = false; // to prevent opening multiple windows

    private enum FieldType { // to reference the fields ArrayList
        TITLE, DESCRIPTION, DURATION
    }

    public EditEventWindow(Event event, CalendarManager calendar, Container parentContainer) {
        if (isWindowOpen) {
            JOptionPane.showMessageDialog(parentContainer, "Another Edit Event window is already open.", "Warning", JOptionPane.WARNING_MESSAGE);
            this.dispose(); // Close the window if another instance is already open
            return;
        }
        isWindowOpen = true;

        this.selectedDateTime = (event instanceof Appointment) ? event.getStartDate() : event.getEndDate(); // set the selectedDateTime to the event's start date if it's an appointment, otherwise set it to the event's end date - due date
        setTitle("Editing " + event.getType() + " \"" + event.getTitle() + "\"");
        setLayout(new GridLayout(0, 2));
        setSize(new Dimension(400, 300));
        getContentPane().setBackground(Color.lightGray);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setIconImage(new ImageIcon("./images/edit_icon.png").getImage());

        add(new JLabel("Title:"));
        fields.add(createField(event.getTitle()));
        add(fields.get(0));

        add(new JLabel("Description:"));
        fields.add(createField(event.getDescription()));
        add(fields.get(1));

        dateLabel = new JLabel(" "); // to be changed later, in the case of an appointment or task
        add(dateLabel);

        dateButton = new JButton(GeneralFunctions.localDateTimeFormatter(selectedDateTime));
        dateButton.setBackground(Color.DARK_GRAY);
        dateButton.setForeground(Color.WHITE);
        add(dateButton);

        dateButton.addActionListener(e -> {
            FrameFunctions.createDateTimePickerWindow(this, dateButton);
            dateButton.setEnabled(false);
            dateButton.setText("Choosing...");
        });

        if (event instanceof Appointment) {
            dateLabel.setText("Start Date:");
            add(new JLabel("Duration (minutes):"));
            fields.add(createField(Long.toString(((Appointment) event).getDuration().toMinutes())));
            add(fields.get(2));
        } else if (event instanceof Task) {
            dateLabel.setText("Due Date:");
            add(new JLabel("Completed:"));
            completedCheckBox = new JCheckBox();
            completedCheckBox.setBackground(Color.lightGray);
            completedCheckBox.setHorizontalAlignment(JCheckBox.CENTER);
            completedCheckBox.setSelected(((Task) event).getCompleted());
            add(completedCheckBox);
        } else {
            this.dispose(); // close the window because the event type is not recognized
            return;
        }

        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> {
            String title = fields.get(FieldType.TITLE.ordinal()).getText();
            String description = fields.get(FieldType.DESCRIPTION.ordinal()).getText();
            LocalDateTime dateTime = selectedDateTime;
            String duration = (event instanceof Appointment) ? fields.get(FieldType.DURATION.ordinal()).getText() : null;
            boolean completed = event instanceof Task && completedCheckBox.isSelected();

            // Validate the fields
            if (!FrameFunctions.validateFields(event.getType(), title, description, duration, dateTime)) {
                JOptionPane.showMessageDialog(this, "Please fill in all the fields with valid data", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // parse the new values and set them to the event
            if (event instanceof Appointment) {
                event.setTitle(title);
                event.setDescription(description);
                event.setStartDate(dateTime);
                event.setEndDate(dateTime.plusMinutes(parseInt(duration)));
            } else {
                event.setTitle(title);
                event.setDescription(description);
                event.setEndDate(dateTime);
                if (completed) {
                    ((Task) event).setCompleted();
                } else {
                    ((Task) event).setUncompleted();
                }
            }
            if (selectedDateTime.isAfter(TimeService.getTeller().now()) && event.hasNotified()) { // if the event is in the future and has been notified, set notified to false because the event has been modified
                event.setNotified(false);
            }

            try {
                calendar.editEvent(event);
                JOptionPane.showMessageDialog(this, "Event successfully edited", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            this.dispose();
        });
        add(saveButton);

        Point location = parentContainer.getLocationOnScreen();
        int screenWidth = (int) Toolkit.getDefaultToolkit().getScreenSize().getWidth();
        int parentContainerWidth = parentContainer.getWidth() + 10;

        // Check if there is enough space to the right of the parent container
        if (location.x + parentContainerWidth + this.getWidth() <= screenWidth) {
            setLocation(location.x + parentContainerWidth, location.y);
        } else if (location.x - parentContainerWidth >= 0) { // Check if there is enough space to the left of the parent container
            setLocation(location.x - parentContainerWidth, location.y);
        } else { // If the parent container is too big and the window can't go left or right, center it
            setLocationRelativeTo(this);
        }
        setVisible(true);

        addWindowListener(new WindowAdapter() { // we change the value of isWindowOpen to false when the window is closed
            @Override
            public void windowClosed(WindowEvent e) {
                isWindowOpen = false;
            }
        });
    }

    @Override
    public void updateDateTime(LocalDateTime selectedDateTime, JButton button) {
        this.selectedDateTime = selectedDateTime;
        button.setText(GeneralFunctions.localDateTimeFormatter(selectedDateTime));
        button.setEnabled(true);
    }

    public static boolean isWindowOpen() {
        return isWindowOpen;
    }

    private static JTextField createField(String value) {
        JTextField field = new JTextField();
        field.setText(value);
        field.setBackground(Color.DARK_GRAY);
        field.setForeground(Color.WHITE);
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }
}
