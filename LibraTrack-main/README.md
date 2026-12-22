# LibraTrack — Console Library Management System

A simple, beginner-friendly console-based Library Management System written in **Core Java (Java 17)** with zero external frameworks, libraries, GUI, or database. All records are stored in memory using standard Java collections (`ArrayList`).

## Project Structure

```
LibraTrack/
├── README.md
└── src/
    ├── Searchable.java
    ├── Book.java
    ├── Member.java
    ├── StudentMember.java
    ├── FacultyMember.java
    ├── Librarian.java
    ├── Loan.java
    ├── Library.java
    ├── Main.java
    ├── DuplicateIdException.java
    ├── BookUnavailableException.java
    ├── MemberNotFoundException.java
    ├── BookNotFoundException.java
    ├── BorrowingLimitReachedException.java
    └── InvalidReturnException.java
```

## Class Design Overview

- **`Searchable` (interface)**: Defines `searchBooks(String query)`, implemented by `Library`.
- **`Book`**: Holds book details and copy counts. `availableCopies` is private and can only be modified through controlled package-private methods `issueCopy()` and `returnCopy()`.
- **`Member` (abstract)**: Stores shared member details (`memberId`, `name`) and the member's `activeLoans` list (exposed only as an unmodifiable view). Declares abstract policy methods overridden by subclasses.
- **`StudentMember` & `FacultyMember`**: Extend `Member` and override borrowing limits, loan periods, and fine rates using configurable `public static final` constants:
  - **Student**: Max `3` books, `14`-day loan, `Rs 2.00`/day fine.
  - **Faculty**: Max `5` books, `30`-day loan, `Rs 1.00`/day fine.
- **`Librarian`**: Represents the operator (`staffId`, `name`) issuing books on behalf of members.
- **`Loan`**: Records an issue/return transaction, computes due date polymorphically from the member's loan period, tracks overdue days, and calculates fines.
- **`Library`**: Implements `Searchable` and holds all business logic, collections (`ArrayList`), validation checks, inventory reporting, and sample data preloading.
- **`Main`**: Handles the console menu, user input validation (numbers, blank fields, strict `yyyy-MM-dd` dates), and friendly error reporting.
- **Custom Exceptions**:
  - `DuplicateIdException` — duplicate book or member ID.
  - `BookUnavailableException` — no copies left to issue.
  - `MemberNotFoundException` — unregistered member ID.
  - `BookNotFoundException` — unknown book ID.
  - `BorrowingLimitReachedException` — member already at max allowed books.
  - `InvalidReturnException` — returning a book not currently issued to that member.

## Preloaded Sample Data

**Books**
| Book ID | Title | Author | Category | Copies |
|---------|-------|--------|----------|--------|
| B101 | Clean Code | Robert C. Martin | Programming | 3 |
| B102 | Effective Java | Joshua Bloch | Programming | 2 |
| B103 | Introduction to Algorithms | Thomas H. Cormen | Algorithms | 1 |
| B104 | Database System Concepts | Abraham Silberschatz | Databases | 2 |
| B105 | Operating System Concepts | Abraham Silberschatz | Systems | 2 |

**Members**
| Member ID | Name | Type |
|-----------|------|------|
| S101 | Aarav Sharma | Student |
| S102 | Priya Verma | Student |
| F201 | Dr. Meera Nair | Faculty |
| F202 | Prof. Rajesh Kumar | Faculty |

## Compile and Run (Java 17)

From the `LibraTrack` directory:

```bash
javac -d out src/*.java
java -cp out Main
```

On Windows PowerShell, if wildcards are not expanded by the shell:

```powershell
$files = Get-ChildItem src\*.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out Main
```

## Notes on Input & Testing

- When issuing or returning a book, enter a date in `yyyy-MM-dd` format (e.g., `2026-12-01`) or press **Enter** to use today's date.
- Returning a book with a date earlier than its issue date is rejected.
- All data is stored in memory and resets when the program exits.
