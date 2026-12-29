package itms.control;

import itms.entity.Application;
import itms.entity.DataStore;

/**
 * &lt;&lt;control&gt;&gt; Strategy interface for the Design Pattern used by
 * {@link PlacementController} (Role 2). Each concrete policy validates one
 * approval rule against the current {@link DataStore}. The controller (the
 * Strategy "context") runs all configured policies before approving an
 * application, demonstrating interface-based polymorphism + delegation.
 */
public interface ApprovalPolicy {

    /**
     * @return {@link Result#ok} if this rule permits approval, otherwise
     *         {@link Result#fail} with a clear reason for the UI.
     */
    Result validate(Application application, DataStore store);
}
