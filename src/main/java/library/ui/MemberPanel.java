package library.ui;

import library.model.*;
import library.store.LibraryStore;
import javax.swing.*;
import java.io.IOException;
import java.util.List;

final class MemberPanel extends RecordPanel<Member> {
    private final LibraryStore store;
    private final JTextField name = new JTextField(24), email = new JTextField(24), phone = new JTextField(24);
    private Integer selectedId;
    MemberPanel(LibraryStore store) {
        super("Members", "ID", "Full name", "Email", "Phone");
        this.store = store;
        field("Full name", name); field("Email", email); field("Phone", phone);
        refresh();
    }
    protected List<Member> fetch() { return store.members(); }
    protected Object[] cells(Member m) { return new Object[]{m.id(), m.fullName(), m.email(), m.phone()}; }
    protected void load(Member m) {
        selectedId = m.id(); name.setText(m.fullName()); email.setText(m.email()); phone.setText(m.phone());
    }
    protected void clear() { selectedId = null; name.setText(""); email.setText(""); phone.setText(""); }
    protected void saveRecord() throws IOException {
        store.save(new Member(selectedId == null ? store.nextMemberId() : selectedId,
                name.getText().trim(), email.getText().trim(), phone.getText().trim()));
    }
    protected void deleteRecord(Member m) throws IOException { store.deleteMember(m.id()); }
}
