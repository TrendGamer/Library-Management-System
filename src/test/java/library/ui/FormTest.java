package library.ui;

import library.model.*;
import library.store.LibraryStore;
import java.awt.*;
import java.nio.file.*;
import java.util.Comparator;
import javax.swing.*;

/** Constructs and refreshes each Swing form without opening a window. */
public final class FormTest {
    private static int tables(Component component) {
        int count = component instanceof JTable ? 1 : 0;
        if (component instanceof Container container)
            for (Component child : container.getComponents()) count += tables(child);
        return count;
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
            });
            System.out.println("Swing form construction tests passed.");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}
