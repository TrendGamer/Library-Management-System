package library.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/** A calendar date without a time zone or time of day. */
public record LibraryDate(LocalDate value) implements Comparable<LibraryDate>, Serializable {
    public LibraryDate { Objects.requireNonNull(value); }
    public static LibraryDate today() { return new LibraryDate(LocalDate.now()); }
    @Override public int compareTo(LibraryDate other) { return value.compareTo(other.value); }
    @Override public String toString() { return value.toString(); }
}
