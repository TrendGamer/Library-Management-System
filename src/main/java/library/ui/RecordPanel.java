package library.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.io.IOException;
import java.util.List;

/** Common editor and table behavior for the three record forms. */
abstract class RecordPanel<T> extends JPanel {
    private final JPanel fields = new JPanel(new GridBagLayout());
    private final JPanel editor = new JPanel(new BorderLayout(8, 8));
    private final JTable table = new JTable();
    private final JButton save = new JButton("Save");
    private final JButton edit = new JButton("Edit");
    private final JButton delete = new JButton("Delete");
    private List<T> rows = List.of();
    private final String[] columns;
    private int fieldRow;
    protected RecordPanel(String title, String... columns) {
        super(new BorderLayout(12, 12));
        this.columns = columns;
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        add(heading, BorderLayout.NORTH);
        editor.setBorder(BorderFactory.createTitledBorder("Record details"));
        editor.add(fields, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton fresh = new JButton("New");
        actions.add(fresh); actions.add(edit); actions.add(save); actions.add(delete);
        edit.setEnabled(false); delete.setEnabled(false);
        editor.add(actions, BorderLayout.SOUTH);
        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.add(editor, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        body.add(new JScrollPane(table), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = table.getSelectedRow();
                boolean selected = index >= 0 && table.convertRowIndexToModel(index) < rows.size();
                edit.setEnabled(selected);
                delete.setEnabled(selected);
            }
        });
        fresh.addActionListener(e -> { table.clearSelection(); resetEditor(); });
        edit.addActionListener(e -> {
            int index = table.getSelectedRow();
            if (index < 0) return;
            T selected = rows.get(table.convertRowIndexToModel(index));
            load(selected);
            editor.setBorder(BorderFactory.createTitledBorder("Editing record #" + cells(selected)[0]));
            save.setText("Save changes");
        });
        save.addActionListener(e -> perform(() -> { saveRecord(); refresh(); }));
        delete.addActionListener(e -> {
            int index = table.getSelectedRow();
            if (index < 0) { message("Select a row to delete."); return; }
            T selected = rows.get(table.convertRowIndexToModel(index));
            if (JOptionPane.showConfirmDialog(this, "Delete the selected record?", "Confirm deletion",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                perform(() -> { deleteRecord(selected); refresh(); });
        });
    }
    protected void field(String label, JComponent component) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fieldRow++; c.gridx = 0; c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 8, 4, 12);
        fields.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        fields.add(component, c);
    }
    protected void refresh() {
        table.clearSelection();
        rows = fetch();
        table.setModel(new AbstractTableModel() {
            public int getRowCount() { return rows.size(); }
            public int getColumnCount() { return columns.length; }
            public String getColumnName(int c) { return columns[c]; }
            public Object getValueAt(int r, int c) { return cells(rows.get(r))[c]; }
            public boolean isCellEditable(int r, int c) { return false; }
        });
        resetEditor();
    }
    private void resetEditor() {
        clear();
        editor.setBorder(BorderFactory.createTitledBorder("New record"));
        save.setText("Save");
    }
    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "Library Management", JOptionPane.INFORMATION_MESSAGE);
    }
    private void perform(Action action) {
        try { action.run(); }
        catch (IllegalArgumentException | IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot complete action", JOptionPane.ERROR_MESSAGE);
        }
    }
    @FunctionalInterface private interface Action { void run() throws IOException; }
    protected abstract List<T> fetch();
    protected abstract Object[] cells(T record);
    protected abstract void load(T record);
    protected abstract void clear();
    protected abstract void saveRecord() throws IOException;
    protected abstract void deleteRecord(T record) throws IOException;
}
