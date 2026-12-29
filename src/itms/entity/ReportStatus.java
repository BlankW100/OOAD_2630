package itms.entity;

/**
 * Review states of a {@link WeeklyReport}.
 * A report starts as PENDING and returns to it when the student resubmits; the
 * assigned academic supervisor can set any of the three.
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
