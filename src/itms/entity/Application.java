package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; A student's application to a specific {@link Opportunity}.
 * Status transitions are driven by the controllers, not by the UI.
 */
public class Application {

    private final String applicationId;
    private final String studentId;
    private final String opportunityId;
    private ApplicationStatus status;

    public Application(String applicationId, String studentId, String opportunityId) {
        this(applicationId, studentId, opportunityId, ApplicationStatus.PENDING);
    }

    public Application(String applicationId, String studentId, String opportunityId,
                       ApplicationStatus status) {
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.opportunityId = opportunityId;
        this.status = status;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getOpportunityId() {
        return opportunityId;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public boolean isPending() {
        return status == ApplicationStatus.PENDING;
    }

    @Override
    public String toString() {
        return applicationId + " [" + status + "]";
    }
}
