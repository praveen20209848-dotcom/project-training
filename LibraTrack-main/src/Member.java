import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Member {
    private final String memberId;
    private final String name;
    private final List<Loan> activeLoans;

    public Member(String memberId, String name) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member name cannot be blank.");
        }
        this.memberId = memberId.trim();
        this.name = name.trim();
        this.activeLoans = new ArrayList<>();
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    // Returns a read-only view so external code cannot mutate loan records directly
    public List<Loan> getActiveLoans() {
        return Collections.unmodifiableList(activeLoans);
    }

    public int getActiveLoanCount() {
        return activeLoans.size();
    }

    public boolean canBorrow() {
        return activeLoans.size() < getMaxBooks();
    }

    public boolean hasActiveLoanForBook(String bookId) {
        return findActiveLoan(bookId) != null;
    }

    public Loan findActiveLoan(String bookId) {
        if (bookId == null) {
            return null;
        }
        for (Loan loan : activeLoans) {
            if (loan.getBook().getBookId().equalsIgnoreCase(bookId.trim())) {
                return loan;
            }
        }
        return null;
    }

    // Package-private controlled methods: only Library can modify loan records
    void addLoan(Loan loan) throws BorrowingLimitReachedException {
        if (loan == null) {
            throw new IllegalArgumentException("Loan cannot be null.");
        }
        if (!canBorrow()) {
            throw new BorrowingLimitReachedException(
                    name + " (" + getMemberType() + ") has reached the borrowing limit of "
                            + getMaxBooks() + " book(s).");
        }
        if (hasActiveLoanForBook(loan.getBook().getBookId())) {
            throw new IllegalStateException(
                    name + " already holds a copy of '" + loan.getBook().getTitle() + "'.");
        }
        activeLoans.add(loan);
    }

    void removeLoan(Loan loan) {
        activeLoans.remove(loan);
    }

    // Polymorphic methods overridden by StudentMember and FacultyMember
    public abstract String getMemberType();

    public abstract int getMaxBooks();

    public abstract int getLoanPeriodDays();

    public abstract double getFinePerDay();

    @Override
    public String toString() {
        return String.format("%-6s | %-22s | %-8s | Borrowed: %d/%d",
                memberId, name, getMemberType(), activeLoans.size(), getMaxBooks());
    }
}
