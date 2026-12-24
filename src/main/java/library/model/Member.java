package library.model;

import java.io.Serializable;

public record Member(int id, String fullName, String email, String phone) implements Serializable {
    @Override public String toString() { return id + " - " + fullName; }
}
