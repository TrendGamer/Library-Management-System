package library;

import library.store.LibraryStore;
import library.ui.LibraryWindow;
import java.nio.file.Path;
import java.io.IOException;
import javax.swing.*;

public final class Main {
    public static void main(String[] args) {
        Path data = Path.of(args.length == 0 ? "data" : args[0]);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new LibraryWindow(new LibraryStore(data)).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Cannot open library data: " + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Cannot start application: " + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
