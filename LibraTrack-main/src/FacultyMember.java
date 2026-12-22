public class FacultyMember extends Member {
    // Configurable policy constants for faculty
    public static final int MAX_BOOKS = 5;
    public static final int LOAN_PERIOD_DAYS = 30;
    public static final double FINE_PER_DAY = 1.0;

    public FacultyMember(String memberId, String name) {
        super(memberId, name);
    }

    @Override
    public String getMemberType() {
        return "Faculty";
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
