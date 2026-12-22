public class Librarian {
    private final String staffId;
    private final String name;

    public Librarian(String staffId, String name) {
        if (staffId == null || staffId.isBlank()) {
            throw new IllegalArgumentException("Staff ID cannot be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Librarian name cannot be blank.");
        }
        this.staffId = staffId.trim();
        this.name = name.trim();
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (ID: " + staffId + ")";
    }
}
