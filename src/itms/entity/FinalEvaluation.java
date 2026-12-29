package itms.entity;

import java.time.LocalDateTime;

/**
 * &lt;&lt;entity&gt;&gt; One-time final evaluation submitted by the assigned
 * {@link CompanySupervisor} for a {@link Placement}. Three criteria scored
 * 1–5 plus a comment and a submission timestamp.
 */
public class FinalEvaluation {

    private final String evaluationId;
    private final String placementId;
    private final int workPerformance;
    private final int professionalism;
    private final int communication;
    private final String comment;
    private final LocalDateTime submittedAt;

    public FinalEvaluation(String evaluationId, String placementId,
                           int workPerformance, int professionalism, int communication,
                           String comment) {
        this(evaluationId, placementId, workPerformance, professionalism, communication,
                comment, LocalDateTime.now());
    }

    public FinalEvaluation(String evaluationId, String placementId,
                           int workPerformance, int professionalism, int communication,
                           String comment, LocalDateTime submittedAt) {
        this.evaluationId = evaluationId;
        this.placementId = placementId;
        this.workPerformance = workPerformance;
        this.professionalism = professionalism;
        this.communication = communication;
        this.comment = comment;
        this.submittedAt = submittedAt;
    }

    public String getEvaluationId() {
        return evaluationId;
    }

    public String getPlacementId() {
        return placementId;
    }

    public int getWorkPerformance() {
        return workPerformance;
    }

    public int getProfessionalism() {
        return professionalism;
    }

    public int getCommunication() {
        return communication;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    /** Average of the three criteria, useful for summary displays. */
    public double getAverageScore() {
        return (workPerformance + professionalism + communication) / 3.0;
    }

    @Override
    public String toString() {
        return "Evaluation " + evaluationId + " (avg " + String.format("%.1f", getAverageScore()) + ")";
    }
}
