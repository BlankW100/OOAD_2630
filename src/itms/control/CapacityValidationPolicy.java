package itms.control;

import itms.entity.Application;
import itms.entity.DataStore;
import itms.entity.Opportunity;

/**
 * &lt;&lt;control&gt;&gt; Concrete Strategy: blocks approval when the target
 * opportunity is already full ({@code approvedCount >= capacity}).
 */
public class CapacityValidationPolicy implements ApprovalPolicy {

    @Override
    public Result validate(Application application, DataStore store) {
        Opportunity opportunity = store.findOpportunity(application.getOpportunityId());
        if (opportunity == null) {
            return Result.fail("Opportunity " + application.getOpportunityId() + " no longer exists.");
        }
        int approvedCount = store.countApprovedForOpportunity(opportunity.getOpportunityId());
        if (approvedCount >= opportunity.getCapacity()) {
            return Result.fail("Capacity reached for " + opportunity.getPosition()
                    + " (" + approvedCount + "/" + opportunity.getCapacity() + ").");
        }
        return Result.ok("Capacity available.");
    }
}
