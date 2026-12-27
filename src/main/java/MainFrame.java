import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private CalendarManager calendar;

    public MainFrame() {
        setTitle("Calendar Manager");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(new ImageIcon("./images/calendar_icon.png").getImage());

        JButton fileChooserButton = new JButton("Click to choose file");
        fileChooserButton.addActionListener(e -> {
            File selectedFile = FrameFunctions.createFileChooser(this);
            if (selectedFile == null) return; // if the user didn't select a file, don't do anything

            try {
                this.calendar = new CalendarManager(selectedFile);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return; // the user can choose another file
            }
            this.getContentPane().removeAll(); // remove all components from the frame to make room for the tabbed pane

            createTabbedPane(this, this.calendar);
        });
        fileChooserButton.setBackground(Color.WHITE);
        add(fileChooserButton);
    }

    private static void createTabbedPane(JFrame frame, CalendarManager calendar) {
        JTabbedPane tabbedPane = new JTabbedPane();
        ArrayList<CalendarManager> allLoadedCalendars = new ArrayList<>();
        ArrayList<CalendarManager> selectedCalendars = new ArrayList<>();
        allLoadedCalendars.add(calendar); // add the calendar that was loaded from the file chooser
        selectedCalendars.add(calendar); // and also add it to the selected calendars list because it's the default selected calendar

        DisplayEventsPanel displayPanel = new DisplayEventsPanel(allLoadedCalendars, selectedCalendars);
        tabbedPane.addTab("Display Events", displayPanel);

        CreateEventPanel eventPanel = new CreateEventPanel(selectedCalendars);
        tabbedPane.addTab("Create Event", eventPanel);

        frame.getContentPane().add(tabbedPane);
        frame.getContentPane().setBackground(Color.GRAY);

        frame.pack();
    }
}