import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library implements Searchable {
    private final String libraryName;
    private final Librarian librarian;
    private final List<Book> books;
    private final List<Member> members;
    private final List<Loan> loanHistory;
    private int nextLoanNumber;

    public Library(String libraryName, Librarian librarian) {
        if (libraryName == null || libraryName.isBlank()) {
            throw new IllegalArgumentException("Library name cannot be blank.");
        }
        if (librarian == null) {
            throw new IllegalArgumentException("Librarian cannot be null.");
        }
        this.libraryName = libraryName.trim();
        this.librarian = librarian;
        this.books = new ArrayList<>();
        this.members = new ArrayList<>();
        this.loanHistory = new ArrayList<>();
        this.nextLoanNumber = 1;
    }

    public String getLibraryName() {
        return libraryName;
    }

    public Librarian getLibrarian() {
        return librarian;
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Member> getAllMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Loan> getLoanHistory() {
        return Collections.unmodifiableList(loanHistory);
    }

    public void addBook(Book book) throws DuplicateIdException {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }
        for (Book existing : books) {
            if (existing.getBookId().equalsIgnoreCase(book.getBookId())) {
                throw new DuplicateIdException("Book ID '" + book.getBookId() + "' already exists.");
            }
        }
        books.add(book);
    }

    public void registerMember(Member member) throws DuplicateIdException {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }
        for (Member existing : members) {
            if (existing.getMemberId().equalsIgnoreCase(member.getMemberId())) {
                throw new DuplicateIdException("Member ID '" + member.getMemberId() + "' already exists.");
            }
        }
        members.add(member);
    }

    public Book findBookById(String bookId) throws BookNotFoundException {
        if (bookId == null || bookId.isBlank()) {
            throw new IllegalArgumentException("Book ID cannot be blank.");
        }
        String trimmed = bookId.trim();
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(trimmed)) {
                return book;
            }
        }
        throw new BookNotFoundException("Book with ID '" + trimmed + "' was not found.");
    }

    public Member findMemberById(String memberId) throws MemberNotFoundException {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be blank.");
        }
        String trimmed = memberId.trim();
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(trimmed)) {
                return member;
            }
        }
        throw new MemberNotFoundException("Member with ID '" + trimmed + "' is not registered.");
    }

    @Override
    public List<Book> searchBooks(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be blank.");
        }
        List<Book> results = new ArrayList<>();
        for (Book book : books) {
            if (book.matches(query)) {
                results.add(book);
            }
        }
        return results;
    }

    public Loan issueBook(String bookId, String memberId, LocalDate issueDate)
            throws BookNotFoundException, MemberNotFoundException,
            BookUnavailableException, BorrowingLimitReachedException {
        if (issueDate == null) {
            throw new IllegalArgumentException("Issue date cannot be null.");
        }

        Book book = findBookById(bookId);
        Member member = findMemberById(memberId);

        if (!book.isAvailable()) {
            throw new BookUnavailableException(
                    "No copies available for '" + book.getTitle() + "' (ID: " + book.getBookId() + ").");
        }
        if (member.hasActiveLoanForBook(book.getBookId())) {
            throw new IllegalStateException(
                    member.getName() + " already holds a copy of '" + book.getTitle()
                            + "' (ID: " + book.getBookId() + ").");
        }
        if (!member.canBorrow()) {
            throw new BorrowingLimitReachedException(
                    member.getName() + " (" + member.getMemberType()
                            + ") has reached the borrowing limit of " + member.getMaxBooks() + " book(s).");
        }

        String loanId = String.format("L%03d", nextLoanNumber++);
        Loan loan = new Loan(loanId, book, member, issueDate, librarian.getName());

        book.issueCopy();
        member.addLoan(loan);
        loanHistory.add(loan);

        return loan;
    }

    public Loan returnBook(String bookId, String memberId, LocalDate returnDate)
            throws BookNotFoundException, MemberNotFoundException, InvalidReturnException {
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null.");
        }

        Book book = findBookById(bookId);
        Member member = findMemberById(memberId);

        Loan activeLoan = member.findActiveLoan(book.getBookId());
        if (activeLoan == null) {
            throw new InvalidReturnException(
                    "Book '" + book.getTitle() + "' (ID: " + book.getBookId()
                            + ") is not currently issued to " + member.getName()
                            + " (ID: " + member.getMemberId() + ").");
        }

        // Validate and record return date first so state stays consistent on error
        activeLoan.markReturned(returnDate);
        book.returnCopy();
        member.removeLoan(activeLoan);

        return activeLoan;
    }

    public List<Loan> getLoansForMember(String memberId) throws MemberNotFoundException {
        Member member = findMemberById(memberId);
        return member.getActiveLoans();
    }

    public List<Loan> getOverdueLoans(LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new IllegalArgumentException("Reference date cannot be null.");
        }
        List<Loan> overdue = new ArrayList<>();
        for (Loan loan : loanHistory) {
            if (loan.isOverdue(referenceDate)) {
                overdue.add(loan);
            }
        }
        return overdue;
    }

    public int getTotalTitles() {
        return books.size();
    }

    public int getTotalCopies() {
        int total = 0;
        for (Book book : books) {
            total += book.getTotalCopies();
        }
        return total;
    }

    public int getIssuedCopies() {
        int issued = 0;
        for (Book book : books) {
            issued += book.getIssuedCopies();
        }
        return issued;
    }

    public int getAvailableCopies() {
        int available = 0;
        for (Book book : books) {
            available += book.getAvailableCopies();
        }
        return available;
    }

    public String getInventorySummary() {
        return String.format(
                "Total Titles     : %d%n"
                        + "Total Copies     : %d%n"
                        + "Issued Copies    : %d%n"
                        + "Available Copies : %d",
                getTotalTitles(), getTotalCopies(), getIssuedCopies(), getAvailableCopies());
    }

    public String getBorrowingPolicy() {
        return String.format(
                "Student Policy : Max %d books | %d-day loan | Fine Rs %.2f per overdue day%n"
                        + "Faculty Policy : Max %d books | %d-day loan | Fine Rs %.2f per overdue day%n"
                        + "General Rules  : Unique IDs required; 1 copy per book per member.",
                StudentMember.MAX_BOOKS, StudentMember.LOAN_PERIOD_DAYS, StudentMember.FINE_PER_DAY,
                FacultyMember.MAX_BOOKS, FacultyMember.LOAN_PERIOD_DAYS, FacultyMember.FINE_PER_DAY);
    }

    public void loadSampleData() {
        try {
            addBook(new Book("B101", "Clean Code", "Robert C. Martin", "Programming", 3));
            addBook(new Book("B102", "Effective Java", "Joshua Bloch", "Programming", 2));
            addBook(new Book("B103", "Introduction to Algorithms", "Thomas H. Cormen", "Algorithms", 1));
            addBook(new Book("B104", "Database System Concepts", "Abraham Silberschatz", "Databases", 2));
            addBook(new Book("B105", "Operating System Concepts", "Abraham Silberschatz", "Systems", 2));

            registerMember(new StudentMember("S101", "Aarav Sharma"));
            registerMember(new StudentMember("S102", "Priya Verma"));
            registerMember(new FacultyMember("F201", "Dr. Meera Nair"));
            registerMember(new FacultyMember("F202", "Prof. Rajesh Kumar"));
        } catch (DuplicateIdException e) {
            // Should not occur with distinct sample IDs
            System.out.println("[Warning] Sample data preload issue: " + e.getMessage());
        }
    }
}
