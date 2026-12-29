package itms.control;

import itms.entity.CompanySupervisor;
import itms.entity.DataStore;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.WeeklyReport;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * &lt;&lt;control&gt;&gt; Role 3 logic. Retrieves weekly reports for an academic
 * supervisor's placements, updates review status + feedback, and records the
 * company supervisor against a placement. Every operation takes the acting
 * supervisor's userId and is refused for placements they do not supervise.
 * No Swing code.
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

    /**
     * Reports of one placement ordered by week number; empty if the placement
     * is not supervised by the given academic supervisor.
     */
    public List<WeeklyReport> getReports(String supervisorUserId, String placementId) {
        if (!supervises(supervisorUserId, store.findPlacement(placementId))) {
            return new ArrayList<>();
        }
        List<WeeklyReport> reports = store.findReportsByPlacement(placementId);
        reports.sort(Comparator.comparingInt(WeeklyReport::getWeekNumber));
        return reports;
    }

    /** Number of reports still awaiting this supervisor's review. */
    public int countPendingReports(String supervisorUserId, String placementId) {
        int count = 0;
        for (WeeklyReport r : getReports(supervisorUserId, placementId)) {
            if (r.getStatus() == ReportStatus.PENDING) {
                count++;
            }
        }
        return count;
    }

    // ---- Review a report ---------------------------------------------------

    /**
     * Updates a report's review status and feedback.
     *
     * <p>Rules:</p>
     * <ul>
     *   <li>Only the academic supervisor assigned to the report's placement
     *       may review it.</li>
     *   <li>Target status must be {@code REVIEWED} or {@code REVISION_REQUIRED}
     *       (a supervisor can never set it back to {@code PENDING}).</li>
     *   <li>Feedback is mandatory when {@code REVISION_REQUIRED}, optional for
     *       {@code REVIEWED}.</li>
     * </ul>
     */
    public Result reviewReport(String supervisorUserId, String reportId,
                               ReportStatus newStatus, String feedback) {
        WeeklyReport report = findReport(reportId);
        if (report == null) {
            return Result.fail("Report not found.");
        }
        if (!supervises(supervisorUserId, store.findPlacement(report.getPlacementId()))) {
            return Result.fail("Only the assigned academic supervisor can review this report.");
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

    /**
     * Records the company supervisor, as reported by the student, against a
     * placement. An existing account is reused when the email matches;
     * otherwise a new account is created for the placement's company. The
     * placement then becomes visible in that company supervisor's account
     * (Visibility Rule §3.4).
     *
     * <p>Rules:</p>
     * <ul>
     *   <li>Only the academic supervisor assigned to the placement may do this.</li>
     *   <li>The company supervisor must belong to the placement's company.</li>
     * </ul>
     */
    public Result recordCompanySupervisor(String supervisorUserId, String placementId,
                                          String name, String email) {
        Placement placement = store.findPlacement(placementId);
        if (placement == null) {
            return Result.fail("Placement not found.");
        }
        if (!supervises(supervisorUserId, placement)) {
            return Result.fail("Only the assigned academic supervisor can record "
                    + "a company supervisor for this placement.");
        }
        if (name == null || name.isBlank()) {
            return Result.fail("Company supervisor name is required.");
        }
        if (email == null || !email.trim().matches("[^\\s@]+@[^\\s@]+")) {
            return Result.fail("A valid company supervisor email is required.");
        }

        CompanySupervisor companySupervisor = store.findCompanySupervisorByEmail(email.trim());
        boolean created = companySupervisor == null;
        if (created) {
            companySupervisor = store.addCompanySupervisor(name.trim(), email.trim(),
                    placement.getCompanyId());
        } else if (!companySupervisor.getCompanyId().equals(placement.getCompanyId())) {
            return Result.fail(companySupervisor.getName()
                    + " belongs to a different company from this placement.");
        }
        placement.setCompanySupervisorId(companySupervisor.getUserId());
        return Result.ok("Recorded " + companySupervisor.getName()
                + (created ? " (new account " : " (existing account ")
                + companySupervisor.getUserId() + ") as company supervisor for placement "
                + placementId + ".");
    }

    /** True if the placement exists and is assigned to this academic supervisor. */
    private boolean supervises(String supervisorUserId, Placement placement) {
        return placement != null && supervisorUserId != null
                && supervisorUserId.equals(placement.getAcademicSupervisorId());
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
