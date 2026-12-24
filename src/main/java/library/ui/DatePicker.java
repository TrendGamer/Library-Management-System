package library.ui;

import library.model.LibraryDate;
import java.awt.*;
import java.time.*;
import javax.swing.*;

/** Read-only date display with a navigable calendar popup. */
public final class DatePicker extends JPanel {
    private final JButton button = new JButton();
    private final JPopupMenu popup = new JPopupMenu();
    private LibraryDate date = LibraryDate.today();
    private YearMonth month = YearMonth.from(date.value());

    public DatePicker() {
        super(new BorderLayout());
        add(button);
        setDate(date);
        button.addActionListener(e -> {
            month = date == null ? YearMonth.now() : YearMonth.from(date.value());
            drawCalendar();
            popup.show(button, 0, button.getHeight());
        });
    }
    public LibraryDate getDate() { return date; }
    @Override public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (button != null) button.setEnabled(enabled);
    }
    public void setDate(LibraryDate value) {
        date = value;
        button.setText((date == null ? "Select date" : date.toString()) + "  ▼");
    }
    private void drawCalendar() {
        popup.removeAll();
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel header = new JPanel(new BorderLayout());
        JButton prev = new JButton("‹"), next = new JButton("›");
        JLabel title = new JLabel(month.toString(), SwingConstants.CENTER);
        header.add(prev, BorderLayout.WEST); header.add(title); header.add(next, BorderLayout.EAST);
        prev.addActionListener(e -> { month = month.minusMonths(1); drawCalendar(); });
        next.addActionListener(e -> { month = month.plusMonths(1); drawCalendar(); });
        panel.add(header, BorderLayout.NORTH);
        JPanel days = new JPanel(new GridLayout(0, 7, 2, 2));
        for (String day : new String[]{"M","T","W","T","F","S","S"})
            days.add(new JLabel(day, SwingConstants.CENTER));
        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int j = 0; j < offset; j++) days.add(new JLabel());
        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            LocalDate value = month.atDay(d);
            JButton day = new JButton(Integer.toString(d));
            day.setMargin(new Insets(3, 5, 3, 5));
            if (date != null && value.equals(date.value())) day.setSelected(true);
            day.addActionListener(e -> { setDate(new LibraryDate(value)); popup.setVisible(false); });
            days.add(day);
        }
        panel.add(days, BorderLayout.CENTER);
        popup.add(panel);
        popup.pack();
    }
}
