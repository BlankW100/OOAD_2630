package itms.control;

import itms.entity.Application;
import itms.entity.DataStore;

/**
 * &lt;&lt;control&gt;&gt; Concrete Strategy: enforces the One-Placement-Per-Student
 * rule — a student who already holds an approved placement cannot be approved
 * into another.
 */
public class SinglePlacementPolicy implements ApprovalPolicy {

    @Override
    public Result validate(Application application, DataStore store) {
        if (store.findPlacementByStudent(application.getStudentId()) != null) {
            return Result.fail("Student " + application.getStudentId()
                    + " already holds an approved placement.");
        }
        return Result.ok("No existing placement.");
    }
}
