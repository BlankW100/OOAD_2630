package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; An approved placement. Created when a Coordinator approves
 * a {@link Application}. Links the student to the opportunity/company and to
 * the two supervisors. Weekly reports and the final evaluation reference this
 * placement by {@code placementId} (held in {@link DataStore}).
 */
public class Placement {

    private final String placementId;
    private final String studentId;
    private final String opportunityId;
    private final String companyId;
    /** Nullable until a Coordinator assigns an academic supervisor. */
    private String academicSupervisorId;
    /** Nullable until an Academic Supervisor records the company supervisor. */
    private String companySupervisorId;

    public Placement(String placementId, String studentId, String opportunityId, String companyId) {
        this.placementId = placementId;
        this.studentId = studentId;
        this.opportunityId = opportunityId;
        this.companyId = companyId;
    }

    public String getPlacementId() {
        return placementId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getOpportunityId() {
        return opportunityId;
    }

    public String getCompanyId() {
        return companyId;
    }

    public String getAcademicSupervisorId() {
        return academicSupervisorId;
    }

    public void setAcademicSupervisorId(String academicSupervisorId) {
        this.academicSupervisorId = academicSupervisorId;
    }

    public boolean hasAcademicSupervisor() {
        return academicSupervisorId != null && !academicSupervisorId.isBlank();
    }

    public String getCompanySupervisorId() {
        return companySupervisorId;
    }

    public void setCompanySupervisorId(String companySupervisorId) {
        this.companySupervisorId = companySupervisorId;
    }

    public boolean hasCompanySupervisor() {
        return companySupervisorId != null && !companySupervisorId.isBlank();
    }

    @Override
    public String toString() {
        return "Placement " + placementId + " (student " + studentId + ")";
    }
}
