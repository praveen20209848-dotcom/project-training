public class StudentMember extends Member {
    // Configurable policy constants for students
    public static final int MAX_BOOKS = 3;
    public static final int LOAN_PERIOD_DAYS = 14;
    public static final double FINE_PER_DAY = 2.0;

    public StudentMember(String memberId, String name) {
        super(memberId, name);
    }

    @Override
    public String getMemberType() {
        return "Student";
    }

    @Override
    public int getMaxBooks() {
        return MAX_BOOKS;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    @Override
    public double getFinePerDay() {
        return FINE_PER_DAY;
    }
}
