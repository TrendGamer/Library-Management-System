package library.ui;

import library.model.*;
import library.store.LibraryStore;
import java.awt.*;
import java.nio.file.*;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** Constructs and refreshes each Swing form without opening a window. */
public final class FormTest {
    private static int tables(Component component) {
        int count = component instanceof JTable ? 1 : 0;
        if (component instanceof Container container)
            for (Component child : container.getComponents()) count += tables(child);
        return count;
    }
    private static <T> List<T> find(Component component, Class<T> type) {
        List<T> result = new ArrayList<>();
        if (type.isInstance(component)) result.add(type.cast(component));
        if (component instanceof Container container)
            for (Component child : container.getComponents()) result.addAll(find(child, type));
        return result;
    }
    private static JButton button(Component panel, String text) {
        return find(panel, JButton.class).stream().filter(b -> text.equals(b.getText()))
                .findFirst().orElseThrow();
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("library-form-test-");
        try {
            LibraryStore store = new LibraryStore(dir);
            store.save(new Book(1, "123", "Book", "Author", "Category", 1));
            store.save(new Member(1, "Member", "member@example.com", "123"));
            store.save(new IssueRecord(1, 1, 1, LibraryDate.today(), LibraryDate.today(), null, LoanStatus.ON_LOAN));
            SwingUtilities.invokeAndWait(() -> {
                RecordPanel<?>[] panels = {new BookPanel(store), new MemberPanel(store), new IssuePanel(store)};
                for (RecordPanel<?> panel : panels) {
                    panel.refresh();
                    if (tables(panel) != 1) throw new AssertionError("Expected one JTable per form");
                }
                BookPanel books = (BookPanel) panels[0];
                JTable table = find(books, JTable.class).get(0);
                List<JTextField> fields = find(books, JTextField.class).stream()
                        .filter(f -> !(f instanceof JFormattedTextField)).toList();
                table.setRowSelectionInterval(0, 0);
                if (!fields.get(0).getText().isEmpty()) throw new AssertionError("Selection should not edit");
                button(books, "Edit").doClick();
                fields.get(1).setText("Updated book");
                button(books, "Save changes").doClick();
                if (!store.books().get(0).title().equals("Updated book"))
                    throw new AssertionError("Edit did not save");
                if (fields.stream().anyMatch(f -> !f.getText().isEmpty()))
                    throw new AssertionError("Form was not cleared after save");
                IssuePanel issues = (IssuePanel) panels[2];
                if (find(issues, DatePicker.class).stream().anyMatch(p -> p.getDate() != null))
                    throw new AssertionError("Issue dates should start empty");
                JTable issueTable = find(issues, JTable.class).get(0);
                issueTable.setRowSelectionInterval(0, 0);
                button(issues, "Edit").doClick();
                button(issues, "Save changes").doClick();
                if (find(issues, DatePicker.class).stream().anyMatch(p -> p.getDate() != null))
                    throw new AssertionError("Issue form was not cleared after save");
            });
            System.out.println("Swing form construction tests passed.");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}
