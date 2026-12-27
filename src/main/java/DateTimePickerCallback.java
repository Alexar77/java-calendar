import javax.swing.JButton;
import java.time.LocalDateTime;

interface DateTimePickerCallback {
    void updateDateTime(LocalDateTime selectedDateTime, JButton button);
}