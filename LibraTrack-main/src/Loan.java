import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {
    private final String loanId;
    private final Book book;
    private final Member member;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final String issuedBy;
    private LocalDate returnDate;
    private double fineAmount;

    public Loan(String loanId, Book book, Member member, LocalDate issueDate, String issuedBy) {
        if (loanId == null || loanId.isBlank()) {
            throw new IllegalArgumentException("Loan ID cannot be blank.");
        }
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }
        if (issueDate == null) {
            throw new IllegalArgumentException("Issue date cannot be null.");
        }
        if (issuedBy == null || issuedBy.isBlank()) {
            throw new IllegalArgumentException("Issued-by librarian name cannot be blank.");
        }

        this.loanId = loanId.trim();
        this.book = book;
        this.member = member;
        this.issueDate = issueDate;
        // Due date is determined polymorphically by the member's loan period
        this.dueDate = issueDate.plusDays(member.getLoanPeriodDays());
        this.issuedBy = issuedBy.trim();
        this.returnDate = null;
        this.fineAmount = 0.0;
    }

    public String getLoanId() {
        return loanId;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getIssuedBy() {
        return issuedBy;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public long getOverdueDays(LocalDate referenceDate) {
        LocalDate effectiveDate = isReturned() ? returnDate : referenceDate;
        if (effectiveDate != null && effectiveDate.isAfter(dueDate)) {
            return ChronoUnit.DAYS.between(dueDate, effectiveDate);
        }
        return 0;
    }

    public boolean isOverdue(LocalDate referenceDate) {
        return !isReturned() && referenceDate != null && referenceDate.isAfter(dueDate);
    }

    // Fine rate is determined polymorphically by member type
    public double calculateFine(LocalDate referenceDate) {
        return getOverdueDays(referenceDate) * member.getFinePerDay();
    }

    // Package-private controlled method: only Library can finalize a return
    double markReturned(LocalDate actualReturnDate) {
        if (isReturned()) {
            throw new IllegalStateException("This loan has already been returned.");
        }
        if (actualReturnDate == null) {
            throw new IllegalArgumentException("Return date cannot be null.");
        }
        if (actualReturnDate.isBefore(issueDate)) {
            throw new IllegalArgumentException(
                    "Return date (" + actualReturnDate + ") cannot be earlier than issue date ("
                            + issueDate + ").");
        }
        this.returnDate = actualReturnDate;
        this.fineAmount = calculateFine(actualReturnDate);
        return this.fineAmount;
    }

    @Override
    public String toString() {
        String status = isReturned()
                ? "Returned on " + returnDate + " | Fine: Rs " + String.format("%.2f", fineAmount)
                : "Issued (by " + issuedBy + ")";
        return String.format("%-5s | %-6s - %-28s | %-6s - %-18s | Issued: %s | Due: %s | %s",
                loanId,
                book.getBookId(), book.getTitle(),
                member.getMemberId(), member.getName(),
                issueDate, dueDate, status);
    }
}
