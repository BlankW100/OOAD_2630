import itms.control.ApplicationController;
import itms.control.EvaluationController;
import itms.control.PlacementController;
import itms.control.ReportController;
import itms.control.Result;
import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.DataStore;
import itms.entity.CompanySupervisor;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;

/**
 * Headless verification of the 5 mandatory functional tests (spec §7), plus
 * seed-data consistency, record editing and supervisor-ownership rules.
 * Lives outside src/. Run with the control/entity
 * layers on the classpath; exercises controllers only (no Swing).
 */
public class SmokeTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        DataStore store = new DataStore();
        store.seedSampleData();

        PlacementController placement = new PlacementController(store);
        ApplicationController application = new ApplicationController(store);
        ReportController report = new ReportController(store);
        EvaluationController evaluation = new EvaluationController(store);

        // ---- Seed data obeys the single-placement rule ---------------------
        boolean seedConsistent = true;
        for (Placement p : store.getPlacements()) {
            for (Application a : store.findApplicationsByStudent(p.getStudentId())) {
                seedConsistent &= !a.isPending();
            }
        }
        check("0 no placed student has a pending application", seedConsistent, "");

        // ---- Test 1: Successful approval + auto-cancel --------------------
        // Alice (S001) has APP001 (OPP001) and APP002 (OPP002) both pending.
        Result r1 = placement.approveApplication("APP001");
        check("1a approval succeeds", r1.isSuccess(), r1.getMessage());
        Application app2 = store.findApplication("APP002");
        check("1b other app auto-cancelled", app2.getStatus() == ApplicationStatus.CANCELLED,
                "APP002 status=" + app2.getStatus());
        check("1c placement created for S001", store.findPlacementByStudent("S001") != null, "");

        // ---- Test 2: Capacity rejection -----------------------------------
        // OPP003 has capacity 1 and 0 approved. Fill it with a fresh student
        // (no existing placement), then a second fresh student's approval on
        // the now-full OPP003 must be blocked by CapacityValidationPolicy.
        Application fill = new Application(store.nextApplicationId(), "T001", "OPP003");
        store.getApplications().add(fill);
        Result rFill = placement.approveApplication(fill.getApplicationId());
        check("2a fill capacity-1 opp", rFill.isSuccess(), rFill.getMessage());
        Application extra = new Application(store.nextApplicationId(), "T002", "OPP003");
        store.getApplications().add(extra);
        Result r2 = placement.approveApplication(extra.getApplicationId());
        check("2b capacity rejection blocks approval", !r2.isSuccess(), r2.getMessage());
        check("2c rejected app stays pending", extra.getStatus() == ApplicationStatus.PENDING,
                "status=" + extra.getStatus());

        // ---- Test 3: Report review + duplicate-week rule ------------------
        // Chen's placement PLC001: RPT002 is Revision Required (week 2).
        Result r3a = report.reviewReport("U-A1", "RPT003", ReportStatus.REVIEWED, "");
        check("3a mark reviewed (no feedback ok)", r3a.isSuccess(), r3a.getMessage());
        Result r3b = report.reviewReport("U-A1", "RPT003", ReportStatus.REVISION_REQUIRED, "");
        check("3b revision requires feedback", !r3b.isSuccess(), r3b.getMessage());
        // Student duplicate week 1 (Reviewed) must be blocked.
        Result r3c = application.submitReport("S003", 1, "dup attempt");
        check("3c duplicate reviewed week blocked", !r3c.isSuccess(), r3c.getMessage());
        // Week 2 is Revision Required -> resubmission allowed and resets to Pending.
        Result r3d = application.submitReport("S003", 2, "improved detail with metrics");
        check("3d revision-required week resubmit allowed", r3d.isSuccess(), r3d.getMessage());

        // ---- Test 4: Evaluation submitted ---------------------------------
        // Bob's PLC002 has company supervisor U-M2 (Priya).
        Result r4 = evaluation.submitEvaluation("U-M2", "PLC002", 5, 4, 4, "Strong intern.");
        check("4a evaluation submitted", r4.isSuccess(), r4.getMessage());
        check("4b evaluation retrievable", evaluation.getEvaluation("PLC002") != null, "");
        // Authorization: wrong supervisor blocked.
        Result r4c = evaluation.submitEvaluation("U-M1", "PLC002", 3, 3, 3, "x");
        check("4c wrong supervisor blocked", !r4c.isSuccess(), r4c.getMessage());
        // Score range.
        Result r4d = evaluation.submitEvaluation("U-M2", "PLC002", 6, 3, 3, "x");
        check("4d out-of-range score blocked", !r4d.isSuccess(), r4d.getMessage());

        // ---- Test 5: Duplicate evaluation rejected ------------------------
        Result r5 = evaluation.submitEvaluation("U-M2", "PLC002", 5, 5, 5, "second try");
        check("5 duplicate evaluation blocked", !r5.isSuccess(), r5.getMessage());

        // ---- Test 6: Coordinator edits companies and opportunities --------
        Result r6a = placement.updateCompany("CO001", "TechSol Bhd", "Putrajaya", "Software");
        check("6a company edited", r6a.isSuccess()
                && store.findCompany("CO001").getName().equals("TechSol Bhd")
                && store.findCompany("CO001").getAddress().equals("Putrajaya"), r6a.getMessage());
        Result r6b = placement.updateCompany("CO001", " ", "x", "x");
        check("6b blank company name blocked", !r6b.isSuccess()
                && store.findCompany("CO001").getAddress().equals("Putrajaya"), r6b.getMessage());
        // OPP001 now has 2 approved placements (Chen and Alice).
        Opportunity opp1 = store.findOpportunity("OPP001");
        Result r6c = placement.updateOpportunity("OPP001", "CO001", "Software Engineer Intern", 3);
        check("6c opportunity edited", r6c.isSuccess() && opp1.getCapacity() == 3
                && opp1.getPosition().equals("Software Engineer Intern"), r6c.getMessage());
        Result r6d = placement.updateOpportunity("OPP001", "CO001", "Software Engineer Intern", 1);
        check("6d capacity below approved count blocked", !r6d.isSuccess()
                && opp1.getCapacity() == 3, r6d.getMessage());
        Result r6e = placement.updateOpportunity("OPP001", "CO002", "Software Engineer Intern", 3);
        check("6e company change blocked once approved", !r6e.isSuccess()
                && opp1.getCompanyId().equals("CO001"), r6e.getMessage());
        placement.createOpportunity("CO001", "QA Intern", 1); // OPP004, nobody approved
        Result r6f = placement.updateOpportunity("OPP004", "CO002", "QA Intern", 1);
        check("6f company change allowed before any approval", r6f.isSuccess()
                && store.findOpportunity("OPP004").getCompanyId().equals("CO002"), r6f.getMessage());
        Result r6g = placement.updateOpportunity("OPP004", "CO002", "QA Intern", 0);
        check("6g zero capacity blocked", !r6g.isSuccess(), r6g.getMessage());

        // ---- Test 7: Only the assigned academic supervisor may act --------
        // PLC001 (Chen, TechSol) belongs to U-A1; U-A2 must be refused.
        Result r7a = report.reviewReport("U-A2", "RPT002", ReportStatus.REVIEWED, "x");
        check("7a other supervisor cannot review", !r7a.isSuccess(), r7a.getMessage());
        check("7b refused review leaves report Pending", report.countPendingReports("U-A1", "PLC001") == 1,
                "pending=" + report.countPendingReports("U-A1", "PLC001"));
        check("7c other supervisor cannot read reports", report.getReports("U-A2", "PLC001").isEmpty()
                && report.getReports("U-A1", "PLC001").size() == 3, "");
        Result r7d = report.recordCompanySupervisor("U-A2", "PLC001", "Mr. David Ng", "david@techsol.com");
        check("7d other supervisor cannot record company supervisor", !r7d.isSuccess()
                && !store.findPlacement("PLC001").hasCompanySupervisor(), r7d.getMessage());

        // ---- Test 8: Record company supervisor by name + email ------------
        int accounts = store.getCompanySupervisors().size();
        Result r8a = report.recordCompanySupervisor("U-A1", "PLC001", "Ms. Priya Nair", "priya@innodata.com");
        check("8a supervisor from another company blocked", !r8a.isSuccess()
                && !store.findPlacement("PLC001").hasCompanySupervisor(), r8a.getMessage());
        Result r8b = report.recordCompanySupervisor("U-A1", "PLC001", "", "new@techsol.com");
        Result r8c = report.recordCompanySupervisor("U-A1", "PLC001", "Lee", "not-an-email");
        check("8b blank name or bad email blocked", !r8b.isSuccess() && !r8c.isSuccess()
                && store.getCompanySupervisors().size() == accounts, r8b.getMessage());
        Result r8d = report.recordCompanySupervisor("U-A1", "PLC001", "David Ng", " David@TechSol.com ");
        check("8c matching email reuses account", r8d.isSuccess()
                && "U-M1".equals(store.findPlacement("PLC001").getCompanySupervisorId())
                && store.getCompanySupervisors().size() == accounts, r8d.getMessage());
        Result r8e = report.recordCompanySupervisor("U-A1", "PLC001", "Lee Mei", "mei@techsol.com");
        CompanySupervisor mei = store.findCompanySupervisorByEmail("mei@techsol.com");
        check("8d new email creates account at placement's company", r8e.isSuccess() && mei != null
                && mei.getCompanyId().equals("CO001"), r8e.getMessage());
        check("8e placement visible to new supervisor only", mei != null
                && evaluation.getAssignedPlacements(mei.getUserId()).size() == 1
                && evaluation.getAssignedPlacements("U-M1").isEmpty(), "");

        // ---- Test 9: Applying, summary count and Pending reviews (fresh data)
        DataStore fresh = new DataStore();
        fresh.seedSampleData();
        int applications = fresh.getApplications().size();
        Result r9a = new ApplicationController(fresh).apply("S002", "OPP001"); // Bob is placed
        check("9a placed student cannot apply again", !r9a.isSuccess()
                && fresh.getApplications().size() == applications, r9a.getMessage());
        Result r9b = new ApplicationController(fresh).apply("S001", "OPP003"); // Alice is not
        check("9b unplaced student can still apply", r9b.isSuccess(), r9b.getMessage());
        // Seed has 2 Reviewed, 1 Revision Required and 1 Pending report.
        PlacementController freshPlacement = new PlacementController(fresh);
        check("9c summary counts only Reviewed reports", freshPlacement.buildSummary().reviewedReports == 2,
                "reviewed=" + freshPlacement.buildSummary().reviewedReports);
        Result r9d = new ReportController(fresh).reviewReport("U-A1", "RPT001", ReportStatus.PENDING, "");
        check("9d report marked Pending without feedback", r9d.isSuccess()
                && new ReportController(fresh).countPendingReports("U-A1", "PLC001") == 2
                && freshPlacement.buildSummary().reviewedReports == 1, r9d.getMessage());

        System.out.println();
        System.out.println("PASSED=" + passed + " FAILED=" + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition, String detail) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + "  -> " + detail);
        }
    }
}
