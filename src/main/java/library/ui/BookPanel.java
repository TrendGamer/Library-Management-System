package library.ui;

import library.model.*;
import library.store.LibraryStore;
import javax.swing.*;
import java.io.IOException;
import java.util.List;

final class BookPanel extends RecordPanel<Book> {
    private final LibraryStore store;
    private final JTextField isbn = new JTextField(24), title = new JTextField(24),
            author = new JTextField(24), category = new JTextField(24);
    private final JSpinner copies = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private Integer selectedId;
    BookPanel(LibraryStore store) {
        super("Books", "ID", "ISBN", "Title", "Author", "Category", "Copies");
        this.store = store;
        field("ISBN", isbn); field("Title", title); field("Author", author);
        field("Category", category); field("Total copies", copies);
        refresh();
    }
    protected List<Book> fetch() { return store.books(); }
    protected Object[] cells(Book b) { return new Object[]{b.id(), b.isbn(), b.title(), b.author(), b.category(), b.totalCopies()}; }
    protected void load(Book b) {
        selectedId = b.id(); isbn.setText(b.isbn()); title.setText(b.title());
        author.setText(b.author()); category.setText(b.category()); copies.setValue(b.totalCopies());
    }
    protected void clear() {
        selectedId = null; isbn.setText(""); title.setText(""); author.setText("");
        category.setText(""); copies.setValue(1);
    }
    protected void saveRecord() throws IOException {
        store.save(new Book(selectedId == null ? store.nextBookId() : selectedId, isbn.getText().trim(),
                title.getText().trim(), author.getText().trim(), category.getText().trim(), (Integer) copies.getValue()));
    }
    protected void deleteRecord(Book b) throws IOException { store.deleteBook(b.id()); }
}
