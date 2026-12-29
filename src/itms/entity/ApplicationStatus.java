package itms.entity;

/**
 * Lifecycle states of a student {@link Application}.
 * Added to the Master Class Diagram to keep UML in sync with the code.
 */
public enum ApplicationStatus {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
