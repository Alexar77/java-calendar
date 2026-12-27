import javax.swing.*;
import java.awt.*;

//Referenced to https://stackoverflow.com/questions/18896345/writing-a-custom-listcellrenderer?rq=4
class CustomCellRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        if (value instanceof Event) {
            // Use the custom method for obtaining the title string
            value = ((Event) value).getTitle(); // we only want to display the title of the event on the JList
        }
        return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
    }
}