package library.ui;

import library.model.*;
import library.store.LibraryStore;
import javax.swing.*;
import java.io.IOException;
import java.util.List;

final class IssuePanel extends RecordPanel<IssueRecord> {
    private final LibraryStore store;
    private final JComboBox<Member> members = new JComboBox<>();
    private final JComboBox<Book> books = new JComboBox<>();
    private final JComboBox<LoanStatus> status = new JComboBox<>(LoanStatus.values());
    private final DatePicker issued = new DatePicker(), due = new DatePicker(), returned = new DatePicker();
    private Integer selectedId;
    IssuePanel(LibraryStore store) {
        super("Issue records", "ID", "Member", "Book", "Issued", "Due", "Returned", "Status");
        this.store = store;
        field("Member", members); field("Book", books); field("Issue date", issued);
        field("Due date", due); field("Status", status); field("Return date", returned);
        status.addActionListener(e -> returned.setEnabled(status.getSelectedItem() == LoanStatus.RETURNED));
        refresh();
    }
    protected List<IssueRecord> fetch() { return store.issues(); }
    protected Object[] cells(IssueRecord i) {
        String member = store.members().stream().filter(m -> m.id() == i.memberId())
                .map(Member::toString).findFirst().orElse("Unknown");
        String book = store.books().stream().filter(b -> b.id() == i.bookId())
                .map(Book::toString).findFirst().orElse("Unknown");
        return new Object[]{i.id(), member, book, i.issuedOn(), i.dueOn(),
                i.returnedOn() == null ? "" : i.returnedOn(), i.status()};
    }
    protected void load(IssueRecord i) {
        selectedId = i.id();
        for (int n = 0; n < members.getItemCount(); n++)
            if (members.getItemAt(n).id() == i.memberId()) members.setSelectedIndex(n);
        for (int n = 0; n < books.getItemCount(); n++)
            if (books.getItemAt(n).id() == i.bookId()) books.setSelectedIndex(n);
        issued.setDate(i.issuedOn()); due.setDate(i.dueOn()); returned.setDate(i.returnedOn());
        status.setSelectedItem(i.status());
    }
    protected void clear() {
        selectedId = null;
        members.removeAllItems(); store.members().forEach(members::addItem);
        books.removeAllItems(); store.books().forEach(books::addItem);
        members.setSelectedIndex(-1); books.setSelectedIndex(-1);
        issued.setDate(null); due.setDate(null); returned.setDate(null);
        status.setSelectedIndex(-1);
        returned.setEnabled(false);
    }
    protected void saveRecord() throws IOException {
        Member member = (Member) members.getSelectedItem();
        Book book = (Book) books.getSelectedItem();
        if (member == null || book == null)
            throw new IllegalArgumentException("Add a book and a member before creating an issue.");
        if (issued.getDate() == null || due.getDate() == null)
            throw new IllegalArgumentException("Select an issue date and a due date.");
        LoanStatus state = (LoanStatus) status.getSelectedItem();
        if (state == null) throw new IllegalArgumentException("Select a loan status.");
        store.save(new IssueRecord(selectedId == null ? store.nextIssueId() : selectedId,
                member.id(), book.id(), issued.getDate(), due.getDate(),
                state == LoanStatus.RETURNED ? returned.getDate() : null, state));
    }
    protected void deleteRecord(IssueRecord i) throws IOException { store.deleteIssue(i.id()); }
}
