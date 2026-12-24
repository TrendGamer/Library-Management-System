package library.store;

import library.model.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.ToIntFunction;

/** Single-process repository. Each entity collection has its own serialized file. */
public final class LibraryStore {
    private final Path directory;
    private List<Book> books;
    private List<Member> members;
    private List<IssueRecord> issues;

    public LibraryStore(Path directory) throws IOException {
        this.directory = directory;
        Files.createDirectories(directory);
        books = read("books.ser", Book.class);
        members = read("members.ser", Member.class);
        issues = read("issues.ser", IssueRecord.class);
        for (IssueRecord issue : issues) {
            if (books.stream().noneMatch(b -> b.id() == issue.bookId()) ||
                members.stream().noneMatch(m -> m.id() == issue.memberId()))
                throw new IOException("An issue references a missing book or member.");
        }
    }

    private <T> List<T> read(String name, Class<T> type) throws IOException {
        Path file = directory.resolve(name);
        if (!Files.exists(file)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            Object value = in.readObject();
            if (!(value instanceof List<?> list)) throw new IOException("Invalid file: " + name);
            List<T> result = new ArrayList<>();
            for (Object item : list) result.add(type.cast(item));
            return result;
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Cannot read " + name, e);
        }
    }

    private void write(String name, List<?> values) throws IOException {
        Path temp = Files.createTempFile(directory, name, ".tmp");
        try {
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(new ArrayList<>(values));
            }
            try {
                Files.move(temp, directory.resolve(name), StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, directory.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temp); }
    }

    public List<Book> books() { return List.copyOf(books); }
    public List<Member> members() { return List.copyOf(members); }
    public List<IssueRecord> issues() { return List.copyOf(issues); }
    private static <T> int next(List<T> list, ToIntFunction<T> id) {
        return Math.addExact(list.stream().mapToInt(id).max().orElse(0), 1);
    }
    public int nextBookId() { return next(books, Book::id); }
    public int nextMemberId() { return next(members, Member::id); }
    public int nextIssueId() { return next(issues, IssueRecord::id); }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
    private static void filled(String... values) {
        for (String value : values) require(value != null && !value.isBlank(), "Complete all required fields.");
    }
    private static <T> List<T> upsert(List<T> source, T item, int id, ToIntFunction<T> key) {
        List<T> result = new ArrayList<>(source);
        if (id <= 0) throw new IllegalArgumentException("Invalid record ID.");
        for (int i = 0; i < result.size(); i++) {
            if (key.applyAsInt(result.get(i)) == id) { result.set(i, item); return result; }
        }
        require(id == next(source, key), "Record ID is no longer available.");
        result.add(item);
        return result;
    }
    public void save(Book b) throws IOException {
        filled(b.isbn(), b.title(), b.author(), b.category());
        require(b.totalCopies() > 0, "Copies must be at least one.");
        require(books.stream().noneMatch(x -> x.id() != b.id() && x.isbn().equalsIgnoreCase(b.isbn())),
                "ISBN already exists.");
        long open = issues.stream().filter(i -> i.bookId() == b.id() && i.status().isOpen()).count();
        require(b.totalCopies() >= open, "Copies cannot be fewer than open loans.");
        List<Book> updated = upsert(books, b, b.id(), Book::id);
        write("books.ser", updated); books = updated;
    }
    public void save(Member m) throws IOException {
        filled(m.fullName(), m.email(), m.phone());
        require(m.email().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "Enter a valid email address.");
        require(members.stream().noneMatch(x -> x.id() != m.id() && x.email().equalsIgnoreCase(m.email())),
                "Email already exists.");
        List<Member> updated = upsert(members, m, m.id(), Member::id);
        write("members.ser", updated); members = updated;
    }
    public void save(IssueRecord i) throws IOException {
        Book book = books.stream().filter(b -> b.id() == i.bookId()).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Select an existing book."));
        require(members.stream().anyMatch(m -> m.id() == i.memberId()), "Select an existing member.");
        require(i.issuedOn() != null && i.dueOn() != null && i.status() != null, "Complete the loan details.");
        require(i.dueOn().compareTo(i.issuedOn()) >= 0, "Due date must be on or after issue date.");
        if (i.status() == LoanStatus.RETURNED) {
            require(i.returnedOn() != null && i.returnedOn().compareTo(i.issuedOn()) >= 0,
                    "Return date must be on or after issue date.");
        } else require(i.returnedOn() == null, "Only returned loans can have a return date.");
        if (i.status().isOpen()) {
            long other = issues.stream().filter(x -> x.id() != i.id() && x.bookId() == i.bookId()
                    && x.status().isOpen()).count();
            require(other < book.totalCopies(), "No copies are available for this book.");
        }
        List<IssueRecord> updated = upsert(issues, i, i.id(), IssueRecord::id);
        write("issues.ser", updated); issues = updated;
    }
    public void deleteBook(int id) throws IOException {
        require(issues.stream().noneMatch(i -> i.bookId() == id), "This book has issue records.");
        List<Book> updated = new ArrayList<>(books);
        require(updated.removeIf(b -> b.id() == id), "Book not found.");
        write("books.ser", updated); books = updated;
    }
    public void deleteMember(int id) throws IOException {
        require(issues.stream().noneMatch(i -> i.memberId() == id), "This member has issue records.");
        List<Member> updated = new ArrayList<>(members);
        require(updated.removeIf(m -> m.id() == id), "Member not found.");
        write("members.ser", updated); members = updated;
    }
    public void deleteIssue(int id) throws IOException {
        List<IssueRecord> updated = new ArrayList<>(issues);
        require(updated.removeIf(i -> i.id() == id), "Issue record not found.");
        write("issues.ser", updated); issues = updated;
    }
}
