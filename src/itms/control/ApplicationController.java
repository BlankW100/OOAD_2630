package itms.control;

import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.DataStore;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.WeeklyReport;

import java.util.ArrayList;
import java.util.List;

/**
 * &lt;&lt;control&gt;&gt; Role 1 logic. Owns applying for opportunities, listing a
 * student's applications, and weekly-report submission/resubmission including
 * the duplicate-week business rule. Contains no Swing code.
 */
public class ApplicationController {

    private final DataStore store;

    public ApplicationController(DataStore store) {
        this.store = store;
    }

    // ---- Browsing / applying ----------------------------------------------

    /** Opportunities that still have at least one free slot. */
    public List<Opportunity> getAvailableOpportunities() {
        List<Opportunity> available = new ArrayList<>();
        for (Opportunity o : store.getOpportunities()) {
            if (store.remainingSlots(o) > 0) {
                available.add(o);
            }
        }
        return available;
    }

    public List<Application> getApplicationsForStudent(String studentId) {
        return store.findApplicationsByStudent(studentId);
    }

    /**
     * Creates a new pending application for the student + opportunity.
     * Rejects duplicates (an existing non-rejected/cancelled application for
     * the same opportunity) and students who already hold a placement, since
     * each student may hold at most one.
     */
    public Result apply(String studentId, String opportunityId) {
        if (store.findOpportunity(opportunityId) == null) {
            return Result.fail("Opportunity not found.");
        }
        if (store.findPlacementByStudent(studentId) != null) {
            return Result.fail("You already hold an approved placement, so you cannot apply for another.");
        }
        for (Application a : store.findApplicationsByStudent(studentId)) {
            if (a.getOpportunityId().equals(opportunityId)
                    && (a.getStatus() == ApplicationStatus.PENDING
                        || a.getStatus() == ApplicationStatus.APPROVED)) {
                return Result.fail("You already have an active application for this opportunity.");
            }
        }
        Application app = new Application(store.nextApplicationId(), studentId, opportunityId);
        store.getApplications().add(app);
        return Result.ok("Application " + app.getApplicationId() + " submitted (Pending).");
    }

    // ---- Weekly reports ----------------------------------------------------

    /** The student's approved placement, or null if they have none. */
    public Placement getApprovedPlacement(String studentId) {
        return store.findPlacementByStudent(studentId);
    }

    public List<WeeklyReport> getReports(String placementId) {
        return store.findReportsByPlacement(placementId);
    }

    /**
     * Submits a weekly report for the student's approved placement.
     *
     * <p>Business rules enforced:</p>
     * <ul>
     *   <li>Only allowed if the student holds an approved placement.</li>
     *   <li>Duplicate {@code weekNumber} is rejected UNLESS the existing report
     *       for that week is {@code REVISION_REQUIRED}; in that case this acts
     *       as a revision and resets the report to {@code PENDING}.</li>
     * </ul>
     */
    public Result submitReport(String studentId, int weekNumber, String activitySummary) {
        if (weekNumber <= 0) {
            return Result.fail("Week number must be a positive integer.");
        }
        if (activitySummary == null || activitySummary.isBlank()) {
            return Result.fail("Activity summary cannot be empty.");
        }
        Placement placement = store.findPlacementByStudent(studentId);
        if (placement == null) {
            return Result.fail("You can only submit reports once you hold an approved placement.");
        }

        for (WeeklyReport existing : store.findReportsByPlacement(placement.getPlacementId())) {
            if (existing.getWeekNumber() == weekNumber) {
                if (existing.getStatus() == ReportStatus.REVISION_REQUIRED) {
                    existing.setActivitySummary(activitySummary);
                    existing.setStatus(ReportStatus.PENDING);
                    existing.setFeedback("");
                    return Result.ok("Week " + weekNumber + " revision submitted; status reset to Pending.");
                }
                return Result.fail("A report for week " + weekNumber
                        + " already exists (status: " + existing.getStatus() + ").");
            }
        }

        WeeklyReport report = new WeeklyReport(store.nextReportId(),
                placement.getPlacementId(), weekNumber, activitySummary);
        store.getWeeklyReports().add(report);
        return Result.ok("Week " + weekNumber + " report submitted (Pending review).");
    }
}
