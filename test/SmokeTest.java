import itms.control.ApplicationController;
import itms.control.EvaluationController;
import itms.control.PlacementController;
import itms.control.ReportController;
import itms.control.Result;
import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.DataStore;
import itms.entity.ReportStatus;

/**
 * Headless verification of the 5 mandatory functional tests (spec §7).
 * Not part of the submission — lives outside src/. Run with the control/entity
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
        Result r3a = report.reviewReport("RPT003", ReportStatus.REVIEWED, "");
        check("3a mark reviewed (no feedback ok)", r3a.isSuccess(), r3a.getMessage());
        Result r3b = report.reviewReport("RPT003", ReportStatus.REVISION_REQUIRED, "");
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
