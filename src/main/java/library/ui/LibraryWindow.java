package library.ui;

import library.store.LibraryStore;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

public final class LibraryWindow extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final BookPanel books;
    private final MemberPanel members;
    private final IssuePanel issues;
    private final Map<String, JToggleButton> navigation = new LinkedHashMap<>();
    private String currentForm;
    public LibraryWindow(LibraryStore store) {
        super("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        books = new BookPanel(store); members = new MemberPanel(store); issues = new IssuePanel(store);
        content.add(books, "Books"); content.add(members, "Members"); content.add(issues, "Issue records");
        JPanel root = new JPanel(new BorderLayout());
        JPanel shortcuts = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        shortcuts.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        shortcuts.add(new JLabel("Forms"));
        ButtonGroup group = new ButtonGroup();
        for (String name : new String[]{"Books", "Members", "Issue records"}) {
            JToggleButton button = new JToggleButton(name);
            button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
            button.setMargin(new Insets(8, 18, 8, 18));
            button.addActionListener(e -> showForm(name));
            navigation.put(name, button);
            group.add(button); shortcuts.add(button);
        }
        root.add(shortcuts, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        JMenuBar bar = new JMenuBar();
        JMenu records = new JMenu("Records");
        records.setMnemonic(KeyEvent.VK_R);
        int shortcut = KeyEvent.VK_1;
        for (String name : new String[]{"Books", "Members", "Issue records"}) {
            JMenuItem item = new JMenuItem(name);
            item.setAccelerator(KeyStroke.getKeyStroke(shortcut++, InputEvent.CTRL_DOWN_MASK));
            item.addActionListener(e -> showForm(name));
            records.add(item);
        }
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(exit); bar.add(file); bar.add(records); setJMenuBar(bar);
        setMinimumSize(new Dimension(780, 650));
        setSize(1000, 760); setLocationRelativeTo(null);
        showForm("Books");
    }
    private void showForm(String name) {
        if (name.equals(currentForm)) return;
        switch (name) {
            case "Books" -> books.refresh();
            case "Members" -> members.refresh();
            case "Issue records" -> issues.refresh();
            default -> throw new IllegalArgumentException(name);
        }
        cards.show(content, name);
        navigation.get(name).setSelected(true);
        currentForm = name;
    }
}
