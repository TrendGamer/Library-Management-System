package library.model;

import java.io.Serializable;

/** Link entity. IDs reference the independently serialized Book and Member records. */
public record IssueRecord(int id, int memberId, int bookId, LibraryDate issuedOn,
                          LibraryDate dueOn, LibraryDate returnedOn, LoanStatus status)
        implements Serializable { }
