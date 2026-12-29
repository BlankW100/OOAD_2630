package itms.entity;

/**
 * Review states of a {@link WeeklyReport}.
 * PENDING is only reachable on first submission or a student resubmission;
 * a supervisor can move it to REVIEWED or REVISION_REQUIRED but never back to PENDING.
 */
public enum ReportStatus {
    PENDING("Pending"),
    REVIEWED("Reviewed"),
    REVISION_REQUIRED("Revision Required");

    private final String label;

    ReportStatus(String label) {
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
