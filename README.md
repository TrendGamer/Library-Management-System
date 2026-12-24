# Library Management System

A Java 17 Swing redevelopment of the Python library management project. The desktop application manages books, members and borrowing records. An issue record links one member to one book.

## Run on Windows

Install a JDK 17 or newer and ensure `java`, `javac` and `jar` are on PATH. From the project directory in PowerShell, run

```powershell
.\run.ps1
```

Alternatively, build with `.\build.ps1` and run `java -jar build/library-management.jar`. An optional argument selects a different data directory, for example `java -jar build/library-management.jar C:\\LibraryData`.

## Using the application

Use the large buttons above the form to switch between Books, Members and Issue records. The **Records** menu also provides navigation, with Ctrl+1, Ctrl+2 and Ctrl+3 shortcuts.

Enter details and select **Save** to create a record. The form clears after a successful save. To edit, select a table row and click **Edit**, then **Save changes**. Use **New** to clear the editor or **Delete** to remove the selected record after confirmation. Table headings can be used for sorting.

1. Add a book with a unique ISBN and at least one copy.
2. Add a member with a unique email address.
3. Create an issue by selecting the member, book, dates and status. The calendar buttons open a date picker.
4. To return a loan, select its row, choose **Returned**, set the return date and save. **Overdue** is a manually selected status.

The application checks required fields, email format, duplicate ISBNs and emails, date order and available copies. Books and members with linked issue records cannot be deleted. Delete the linked issues first if their removal is intended.

## Persistence

Records are saved immediately using Java object serialization in three separate files under `data/` by default.

| File | Contents |
| --- | --- |
| `books.ser` | Book records |
| `members.ser` | Member records |
| `issues.ser` | Issue records with book and member IDs |

Files are created on the first save for each record type. Back up the entire data directory together. The application is intended for one running instance per data directory. Only open trusted serialization files.

## Project files

- `src/main/java/library/model/` contains the three entities, the date class and the status enum.
- `src/main/java/library/store/` contains persistence and validation.
- `src/main/java/library/ui/` contains the Swing forms, menu and calendar picker.
- `docs/Project-Report.pdf` contains the project description, ERD and class diagram.
- `docs/*.puml` contains editable diagram definitions.

## Tests

Run `.\test.ps1` to compile and execute the dependency-free storage integration tests. Tests use a temporary directory and do not modify application data.

## Design

Each member can have many issue records and each book can appear in many issue records. Each issue refers to exactly one member and one book. The link is represented by IDs so that editing a book or member does not duplicate its data in the issue file.
