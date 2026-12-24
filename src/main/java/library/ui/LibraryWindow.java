package library.ui;

import library.store.LibraryStore;
import java.awt.*;
import javax.swing.*;

public final class LibraryWindow extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final BookPanel books;
    private final MemberPanel members;
    private final IssuePanel issues;
    public LibraryWindow(LibraryStore store) {
        super("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        books = new BookPanel(store); members = new MemberPanel(store); issues = new IssuePanel(store);
        content.add(books, "Books"); content.add(members, "Members"); content.add(issues, "Issue records");
        setContentPane(content);
        JMenuBar bar = new JMenuBar();
        JMenu records = new JMenu("Records");
        for (String name : new String[]{"Books", "Members", "Issue records"}) {
            JMenuItem item = new JMenuItem(name);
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
        switch (name) {
            case "Books" -> books.refresh();
            case "Members" -> members.refresh();
            case "Issue records" -> issues.refresh();
            default -> throw new IllegalArgumentException(name);
        }
        cards.show(content, name);
    }
}
