package itms.control;

import itms.entity.DataStore;
import itms.entity.FinalEvaluation;
import itms.entity.Placement;

import java.util.ArrayList;
import java.util.List;

/**
 * &lt;&lt;control&gt;&gt; Role 4 logic. Loads the placements assigned to a company
 * supervisor and validates/saves the one-time final evaluation. No Swing code.
 */
public class EvaluationController {

    private static final int MIN_SCORE = 1;
    private static final int MAX_SCORE = 5;

    private final DataStore store;

    public EvaluationController(DataStore store) {
        this.store = store;
    }

    /** Placements for which this company supervisor is responsible. */
    public List<Placement> getAssignedPlacements(String companySupervisorUserId) {
        List<Placement> result = new ArrayList<>();
        for (Placement p : store.getPlacements()) {
            if (companySupervisorUserId.equals(p.getCompanySupervisorId())) {
                result.add(p);
            }
        }
        return result;
    }

    public FinalEvaluation getEvaluation(String placementId) {
        return store.findEvaluationByPlacement(placementId);
    }

    public boolean hasEvaluation(String placementId) {
        return store.findEvaluationByPlacement(placementId) != null;
    }

    /**
     * Submits the single final evaluation for a placement.
     *
     * <p>Strict rules (§3.5):</p>
     * <ul>
     *   <li>Placement must exist and be assigned to a company supervisor.</li>
     *   <li>Only the <b>assigned</b> company supervisor may submit.</li>
     *   <li>Exactly one evaluation per placement — duplicates are blocked.</li>
     *   <li>All three scores must be integers in the range 1–5.</li>
     * </ul>
     */
    public Result submitEvaluation(String companySupervisorUserId, String placementId,
                                   int workPerformance, int professionalism, int communication,
                                   String comment) {
        Placement placement = store.findPlacement(placementId);
        if (placement == null) {
            return Result.fail("Placement not found.");
        }
        if (!placement.hasCompanySupervisor()) {
            return Result.fail("This placement has no company supervisor assigned yet.");
        }
        if (!placement.getCompanySupervisorId().equals(companySupervisorUserId)) {
            return Result.fail("Only the assigned company supervisor can evaluate this placement.");
        }
        if (hasEvaluation(placementId)) {
            return Result.fail("A final evaluation already exists for this placement; "
                    + "duplicate submissions are not allowed.");
        }
        Result scoreCheck = validateScores(workPerformance, professionalism, communication);
        if (!scoreCheck.isSuccess()) {
            return scoreCheck;
        }
        if (comment == null || comment.isBlank()) {
            return Result.fail("A short comment is required.");
        }

        FinalEvaluation evaluation = new FinalEvaluation(store.nextEvaluationId(), placementId,
                workPerformance, professionalism, communication, comment);
        store.getFinalEvaluations().add(evaluation);
        return Result.ok("Final evaluation " + evaluation.getEvaluationId() + " submitted.");
    }

    private Result validateScores(int... scores) {
        for (int score : scores) {
            if (score < MIN_SCORE || score > MAX_SCORE) {
                return Result.fail("Each score must be an integer from "
                        + MIN_SCORE + " to " + MAX_SCORE + ".");
            }
        }
        return Result.ok("Scores valid.");
    }
}
