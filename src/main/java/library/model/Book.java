package library.model;

import java.io.Serializable;

public record Book(int id, String isbn, String title, String author, String category,
                   int totalCopies) implements Serializable {
    @Override public String toString() { return id + " - " + title; }
}
