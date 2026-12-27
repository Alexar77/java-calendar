import gr.hua.dit.oop2.calendar.TimeService;
import gr.hua.dit.oop2.calendar.TimeTeller;
import net.fortuna.ical4j.data.CalendarBuilder;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.UtilDateModel;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
import java.util.Properties;

import static java.lang.Integer.parseInt;

public class FrameFunctions {
    public static void createDateTimePickerWindow(DateTimePickerCallback callback, JButton dateButton) { // Here it might show a warning for "DateTimePickerCallback" that it's defined outside of visibility scope, but it's IDE related problem (it only shows on IntelliJ and not vscode for example)
        JFrame pickerWindow = new JFrame("Date Picker");
        pickerWindow.setIconImage(new ImageIcon("./images/calendar_icon.png").getImage());
        pickerWindow.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        pickerWindow.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pickerWindow.setResizable(false);

        UtilDateModel model = new UtilDateModel(Date.from(TimeService.getTeller().now().atZone(ZoneId.systemDefault()).toInstant()));
        Properties properties = new Properties();
        properties.put("text.today", "Today");
        properties.put("text.month", "Month");
        properties.put("text.year", "Year");

        JDatePanelImpl datePanel = new JDatePanelImpl(model, properties);

        SpinnerNumberModel hourModel = new SpinnerNumberModel(12, 0, 23, 1);
        JSpinner hourSpinner = new JSpinner(hourModel);

        SpinnerNumberModel minuteModel = new SpinnerNumberModel(0, 0, 59, 5);
        JSpinner minuteSpinner = new JSpinner(minuteModel);

        pickerWindow.add(datePanel);
        pickerWindow.add(new JLabel("Time: "));
        pickerWindow.add(hourSpinner);
        pickerWindow.add(new JLabel(":"));
        pickerWindow.add(minuteSpinner);

        JButton submit = new JButton("Submit");
        submit.addActionListener(e -> {
            if (model.getValue() == null) { // the user cleared the date
                JOptionPane.showMessageDialog(pickerWindow, "Please select a date", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            LocalDateTime selectedDateTime = getSelectedDateTimeFromPicker(model, hourSpinner, minuteSpinner);
            callback.updateDateTime(selectedDateTime, dateButton);
            pickerWindow.dispose();
        });
        pickerWindow.add(submit);

        pickerWindow.setSize(500, 240);
        pickerWindow.setLocationRelativeTo(dateButton.getParent());
        pickerWindow.setVisible(true);
    }

    private static LocalDateTime getSelectedDateTimeFromPicker(UtilDateModel model, JSpinner hourSpinner, JSpinner minuteSpinner) {
        Date selectedDate = model.getValue();
        int selectedHour = (int) hourSpinner.getValue();
        int selectedMinute = (int) minuteSpinner.getValue();

        return LocalDateTime.ofInstant(selectedDate.toInstant(), ZoneId.systemDefault())
                .withHour(selectedHour)
                .withMinute(selectedMinute)
                .withSecond(0)
                .withNano(0);
    }

    public static void createCalendarsSelectorWindow(ArrayList<CalendarManager> allCalendars, ArrayList<CalendarManager> selectedCalendars, JButton refreshButton, CalendarFilesEditingCallback callback) {
        JFrame calendarsSelectorWindow = new JFrame("Calendars selector");
        calendarsSelectorWindow.setIconImage(new ImageIcon("./images/calendar_icon.png").getImage());
        calendarsSelectorWindow.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        calendarsSelectorWindow.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        calendarsSelectorWindow.setResizable(false);

        JPanel calendarsPanel = new JPanel();
        calendarsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (CalendarManager calendar : allCalendars) {
            listModel.addElement(calendar.getFile().getName());
        }

        JList<String> filesList = new JList<>(listModel);
        filesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        filesList.setSelectedIndex(0); // select the first file by default
        filesList.setToolTipText("Click on a file to select only one, or hold Ctrl to select multiple files");
        JScrollPane scrollPane = new JScrollPane(filesList);
        scrollPane.setPreferredSize(new Dimension(150, 200));
        calendarsSelectorWindow.add(scrollPane);

        JButton addButton = new JButton("Add");
        addButton.setToolTipText("Add a new calendar file");
        addButton.addActionListener(e -> {
            File selectedFile = FrameFunctions.createFileChooser(calendarsSelectorWindow);
            if (selectedFile == null) return; // if the user didn't select a file, don't do anything

            try {
                if (checkDuplicateFile(selectedFile, allCalendars, calendarsSelectorWindow)) return; // if the file is already loaded, don't do anything

                allCalendars.add(new CalendarManager(selectedFile));
                listModel.addElement(selectedFile.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(calendarsSelectorWindow, "Couldn't load file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        calendarsSelectorWindow.add(addButton);

        JButton load = new JButton("Load");
        load.setToolTipText("Load the selected calendars files and display their events");
        load.addActionListener(e -> {
            if (filesList.getSelectedIndices().length == 0) {
                JOptionPane.showMessageDialog(calendarsSelectorWindow, "You didn't select any files and no changes were made.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            selectedCalendars.clear(); // clear the selected calendars list to add the new selected calendars from the user
            for (int index : filesList.getSelectedIndices()) {
                selectedCalendars.add(allCalendars.get(index));
            }

            refreshButton.doClick();
            calendarsSelectorWindow.dispose();
        });
        calendarsSelectorWindow.add(load);
        calendarsSelectorWindow.pack(); // to resize the window to fit the components
        calendarsSelectorWindow.setLocationRelativeTo(refreshButton.getParent());
        calendarsSelectorWindow.setVisible(true);

        calendarsSelectorWindow.addWindowListener(new WindowAdapter() { // we change the value of isWindowOpen to false when the window is closed
            @Override
            public void windowClosed(WindowEvent e) {
                System.out.println("Calendars selector window closed");
                callback.updateCalendarsEditingStatus(false);
            }
        });
    }

    private static boolean checkDuplicateFile(File file, ArrayList<CalendarManager> allCalendars, JFrame parentFrame) {
        for (CalendarManager calendarManager : allCalendars) {
            if (calendarManager.getFile().getAbsolutePath().equals(file.getAbsolutePath())) {
                JOptionPane.showMessageDialog(parentFrame, "This event file is already loaded", "Error", JOptionPane.ERROR_MESSAGE);
                return true;
            }
        }
        return false;
    }

    public static boolean validateFields(String eventType, String title, String description, String duration, LocalDateTime selectedDateTime) {
        if (title.isBlank() || description.isEmpty() || selectedDateTime == null) {
            return false;
        }
        if (eventType.equals("Appointment")) {
            try {
                if (parseInt(duration) <= 0) return false; // a file with an event that ends before it starts can't be opened again
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    public static File createFileChooser(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser();

        int result = fileChooser.showOpenDialog(parentFrame);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();

            if (fileChooser.getSelectedFile().exists() && !isValidICalFormat(fileChooser.getSelectedFile())) { // Invalid iCal format in the selected file
                JOptionPane.showMessageDialog(parentFrame, "The selected file doesn't have valid ical format.\nPlease choose other file.", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            } else {
                return selectedFile;
            }
        } else {
            return null;
        }
    }

    private static boolean isValidICalFormat(File file) {
        try (FileInputStream input = new FileInputStream(file)) {
            new CalendarBuilder().build(input);
            return true;  // Parsing successful, valid iCal file
        } catch (Exception e) {
            return false; // Parsing failed, not a valid iCal file
        }
    }
}
