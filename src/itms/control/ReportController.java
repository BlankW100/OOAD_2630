package itms.control;

import itms.entity.CompanySupervisor;
import itms.entity.DataStore;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.WeeklyReport;

import java.util.ArrayList;
import java.util.List;

/**
 * &lt;&lt;control&gt;&gt; Role 3 logic. Retrieves weekly reports for an academic
 * supervisor's placements, updates review status + feedback, and records the
 * company supervisor against a placement. No Swing code.
 */
public class ReportController {

    private final DataStore store;

    public ReportController(DataStore store) {
        this.store = store;
    }

    // ---- Placements & reports for this supervisor -------------------------

    /** Placements supervised by the given academic supervisor (by userId). */
    public List<Placement> getSupervisedPlacements(String supervisorUserId) {
        List<Placement> result = new ArrayList<>();
        for (Placement p : store.getPlacements()) {
            if (supervisorUserId.equals(p.getAcademicSupervisorId())) {
                result.add(p);
            }
        }
        return result;
    }

    public List<WeeklyReport> getReports(String placementId) {
        return store.findReportsByPlacement(placementId);
    }

    // ---- Review a report ---------------------------------------------------

    /**
     * Updates a report's review status and feedback.
     *
     * <p>Rules:</p>
     * <ul>
     *   <li>Target status must be {@code REVIEWED} or {@code REVISION_REQUIRED}
     *       (a supervisor can never set it back to {@code PENDING}).</li>
     *   <li>Feedback is mandatory when {@code REVISION_REQUIRED}, optional for
     *       {@code REVIEWED}.</li>
     * </ul>
     */
    public Result reviewReport(String reportId, ReportStatus newStatus, String feedback) {
        WeeklyReport report = findReport(reportId);
        if (report == null) {
            return Result.fail("Report not found.");
        }
        if (newStatus != ReportStatus.REVIEWED && newStatus != ReportStatus.REVISION_REQUIRED) {
            return Result.fail("A review can only set status to Reviewed or Revision Required.");
        }
        if (newStatus == ReportStatus.REVISION_REQUIRED && (feedback == null || feedback.isBlank())) {
            return Result.fail("Feedback is mandatory when requesting a revision.");
        }
        report.setStatus(newStatus);
        report.setFeedback(feedback == null ? "" : feedback);
        return Result.ok("Report " + reportId + " marked " + newStatus + ".");
    }

    // ---- Record the company supervisor ------------------------------------

    public List<CompanySupervisor> getCompanySupervisors() {
        return store.getCompanySupervisors();
    }

    /**
     * Records/assigns the company supervisor against a placement. The placement
     * then becomes immediately visible in that company supervisor's account
     * (Visibility Rule §3.4).
     */
    public Result recordCompanySupervisor(String placementId, String companySupervisorUserId) {
        Placement placement = store.findPlacement(placementId);
        if (placement == null) {
            return Result.fail("Placement not found.");
        }
        CompanySupervisor supervisor = store.findCompanySupervisor(companySupervisorUserId);
        if (supervisor == null) {
            return Result.fail("Company supervisor not found.");
        }
        placement.setCompanySupervisorId(supervisor.getUserId());
        return Result.ok("Recorded " + supervisor.getName()
                + " as company supervisor for placement " + placementId + ".");
    }

    private WeeklyReport findReport(String reportId) {
        for (WeeklyReport r : store.getWeeklyReports()) {
            if (r.getReportId().equals(reportId)) {
                return r;
            }
        }
        return null;
    }
}
