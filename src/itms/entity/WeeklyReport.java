package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; A weekly progress report submitted by a student against
 * an approved {@link Placement}. Reviewed by the Academic Supervisor.
 */
public class WeeklyReport {

    private final String reportId;
    private final String placementId;
    private final int weekNumber;
    private String activitySummary;
    private ReportStatus status;
    private String feedback;

    public WeeklyReport(String reportId, String placementId, int weekNumber,
                        String activitySummary) {
        this(reportId, placementId, weekNumber, activitySummary, ReportStatus.PENDING, "");
    }

    public WeeklyReport(String reportId, String placementId, int weekNumber,
                        String activitySummary, ReportStatus status, String feedback) {
        this.reportId = reportId;
        this.placementId = placementId;
        this.weekNumber = weekNumber;
        this.activitySummary = activitySummary;
        this.status = status;
        this.feedback = feedback;
    }

    public String getReportId() {
        return reportId;
    }

    public String getPlacementId() {
        return placementId;
    }

    public int getWeekNumber() {
        return weekNumber;
    }

    public String getActivitySummary() {
        return activitySummary;
    }

    public void setActivitySummary(String activitySummary) {
        this.activitySummary = activitySummary;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    @Override
    public String toString() {
        return "Week " + weekNumber + " [" + status + "]";
    }
}
