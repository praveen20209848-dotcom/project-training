public class Book {
    private final String bookId;
    private final String title;
    private final String author;
    private final String category;
    private final int totalCopies;
    private int availableCopies;

    public Book(String bookId, String title, String author, String category, int totalCopies) {
        this.bookId = requireNonBlank(bookId, "Book ID");
        this.title = requireNonBlank(title, "Title");
        this.author = requireNonBlank(author, "Author");
        this.category = requireNonBlank(category, "Category");

        if (totalCopies < 1) {
            throw new IllegalArgumentException("Total copy count must be at least 1.");
        }

        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getIssuedCopies() {
        return totalCopies - availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    // Controlled method: availability can only be decremented through issueCopy()
    void issueCopy() throws BookUnavailableException {
        if (availableCopies <= 0) {
            throw new BookUnavailableException(
                    "No copies available for book '" + title + "' (ID: " + bookId + ").");
        }
        availableCopies--;
    }

    // Controlled method: availability can only be incremented through returnCopy()
    void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException(
                    "All copies of book '" + title + "' (ID: " + bookId + ") are already in the library.");
        }
        availableCopies++;
    }

    public boolean matches(String query) {
        if (query == null || query.isBlank()) {
            return false;
        }
        String lower = query.trim().toLowerCase();
        return bookId.toLowerCase().contains(lower)
                || title.toLowerCase().contains(lower)
                || author.toLowerCase().contains(lower);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-30s | %-22s | %-12s | Available: %d/%d",
                bookId, title, author, category, availableCopies, totalCopies);
    }
}
