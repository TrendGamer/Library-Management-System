package library;

import library.model.*;
import library.store.LibraryStore;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.Comparator;

/** Dependency-free integration test. Uses a temporary directory only. */
public final class StoreTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void rejected(RunnableWithIo action) throws Exception {
        try { action.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected validation failure");
    }
    @FunctionalInterface private interface RunnableWithIo { void run() throws Exception; }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("library-test-");
        try {
            LibraryStore store = new LibraryStore(dir);
            Book book = new Book(store.nextBookId(), "9780000000001", "Test Book", "Author", "Science", 1);
            Member member = new Member(store.nextMemberId(), "Test Member", "member@example.com", "123");
            store.save(book); store.save(member);
            rejected(() -> store.save(new Book(store.nextBookId(), book.isbn(), "Duplicate", "A", "B", 1)));
            rejected(() -> store.save(new Member(store.nextMemberId(), "Bad", "invalid", "123")));
            LibraryDate today = LibraryDate.today();
            LibraryDate later = new LibraryDate(LocalDate.now().plusDays(14));
            IssueRecord issue = new IssueRecord(store.nextIssueId(), member.id(), book.id(), today, later, null, LoanStatus.ON_LOAN);
            store.save(issue);
            rejected(() -> store.deleteBook(book.id()));
            rejected(() -> store.deleteMember(member.id()));
            rejected(() -> store.save(new IssueRecord(store.nextIssueId(), member.id(), book.id(), today, later, null, LoanStatus.ON_LOAN)));
            rejected(() -> store.save(new IssueRecord(issue.id(), member.id(), book.id(), later, today, null, LoanStatus.ON_LOAN)));
            rejected(() -> store.save(new IssueRecord(issue.id(), member.id(), book.id(), today, later, null, LoanStatus.RETURNED)));
            store.save(new IssueRecord(issue.id(), member.id(), book.id(), today, later, today, LoanStatus.RETURNED));
            LibraryStore reopened = new LibraryStore(dir);
            check(reopened.books().equals(store.books()), "Books did not round-trip");
            check(reopened.members().equals(store.members()), "Members did not round-trip");
            check(reopened.issues().equals(store.issues()), "Issues did not round-trip");
            for (String name : new String[]{"books.ser", "members.ser", "issues.ser"})
                check(Files.exists(dir.resolve(name)), "Missing serialized file " + name);
            reopened.deleteIssue(issue.id()); reopened.deleteBook(book.id()); reopened.deleteMember(member.id());
            LibraryStore empty = new LibraryStore(dir);
            check(empty.books().isEmpty() && empty.members().isEmpty() && empty.issues().isEmpty(), "Delete failed");
            System.out.println("Store integration tests passed.");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}
