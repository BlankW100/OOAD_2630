package itms.control;

import itms.entity.AcademicSupervisor;
import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.Company;
import itms.entity.DataStore;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.WeeklyReport;

import java.util.ArrayList;
import java.util.List;

/**
 * &lt;&lt;control&gt;&gt; Role 2 logic. Manages company/opportunity records, approves
 * or rejects applications, assigns academic supervisors, and produces the
 * summary dashboard counts.
 *
 * <p><b>Design Pattern — Strategy.</b> Approval rules are encapsulated as
 * {@link ApprovalPolicy} strategies ({@link CapacityValidationPolicy},
 * {@link SinglePlacementPolicy}). This controller is the Strategy context: it
 * holds a list of policies and delegates each approval check to them before
 * creating a placement. New rules can be added without touching the approval
 * flow.</p>
 */
public class PlacementController {

    private final DataStore store;
    private final List<ApprovalPolicy> approvalPolicies = new ArrayList<>();

    private int companySeq = 0;
    private int opportunitySeq = 0;

    public PlacementController(DataStore store) {
        this.store = store;
        // Configure the Strategy chain run before every approval.
        approvalPolicies.add(new CapacityValidationPolicy());
        approvalPolicies.add(new SinglePlacementPolicy());
    }

    // ---- Company / opportunity CRUD ---------------------------------------

    public List<Company> getCompanies() {
        return store.getCompanies();
    }

    public List<Opportunity> getOpportunities() {
        return store.getOpportunities();
    }

    public Result createCompany(String name, String address, String industry) {
        if (name == null || name.isBlank()) {
            return Result.fail("Company name is required.");
        }
        String id = String.format("CO%03d", nextCompanySeq());
        store.getCompanies().add(new Company(id, name, address, industry));
        return Result.ok("Company " + id + " created.");
    }

    public Result updateCompany(String companyId, String name, String address, String industry) {
        Company company = store.findCompany(companyId);
        if (company == null) {
            return Result.fail("Company not found.");
        }
        if (name == null || name.isBlank()) {
            return Result.fail("Company name is required.");
        }
        company.setName(name);
        company.setAddress(address);
        company.setIndustry(industry);
        return Result.ok("Company " + companyId + " updated.");
    }

    public Result createOpportunity(String companyId, String position, int capacity) {
        if (store.findCompany(companyId) == null) {
            return Result.fail("Select a valid company first.");
        }
        if (position == null || position.isBlank()) {
            return Result.fail("Position title is required.");
        }
        if (capacity < 1) {
            return Result.fail("Capacity must be at least 1.");
        }
        String id = String.format("OPP%03d", nextOpportunitySeq());
        store.getOpportunities().add(new Opportunity(id, companyId, position, capacity));
        return Result.ok("Opportunity " + id + " created.");
    }

    /**
     * Edits an opportunity. Capacity can never drop below the slots already
     * approved, and the company is fixed once a placement exists because the
     * placement and its company supervisor belong to that company.
     */
    public Result updateOpportunity(String opportunityId, String companyId,
                                    String position, int capacity) {
        Opportunity opportunity = store.findOpportunity(opportunityId);
        if (opportunity == null) {
            return Result.fail("Opportunity not found.");
        }
        if (store.findCompany(companyId) == null) {
            return Result.fail("Select a valid company first.");
        }
        if (position == null || position.isBlank()) {
            return Result.fail("Position title is required.");
        }
        if (capacity < 1) {
            return Result.fail("Capacity must be at least 1.");
        }
        int approvedCount = store.countApprovedForOpportunity(opportunityId);
        if (capacity < approvedCount) {
            return Result.fail("Capacity cannot be below the number already approved ("
                    + approvedCount + ").");
        }
        if (approvedCount > 0 && !companyId.equals(opportunity.getCompanyId())) {
            return Result.fail("The company cannot be changed once a placement has been approved.");
        }
        opportunity.setCompanyId(companyId);
        opportunity.setPosition(position);
        opportunity.setCapacity(capacity);
        return Result.ok("Opportunity " + opportunityId + " updated.");
    }

    // ---- Approve / reject --------------------------------------------------

    public List<Application> getApplications() {
        return store.getApplications();
    }

    /**
     * Approves a pending application. Runs every {@link ApprovalPolicy}
     * (Strategy) first; if all pass, creates the {@link Placement} and
     * automatically cancels every other non-finalised application by the same
     * student (One-Placement-Per-Student rule).
     */
    public Result approveApplication(String applicationId) {
        Application application = store.findApplication(applicationId);
        if (application == null) {
            return Result.fail("Application not found.");
        }
        if (!application.isPending()) {
            return Result.fail("Only Pending applications can be approved (current: "
                    + application.getStatus() + ").");
        }

        // Strategy pattern: delegate each rule to its policy.
        for (ApprovalPolicy policy : approvalPolicies) {
            Result check = policy.validate(application, store);
            if (!check.isSuccess()) {
                return check; // rule blocked approval; application stays Pending
            }
        }

        application.setStatus(ApplicationStatus.APPROVED);
        Opportunity opportunity = store.findOpportunity(application.getOpportunityId());
        Placement placement = new Placement(store.nextPlacementId(),
                application.getStudentId(), application.getOpportunityId(),
                opportunity.getCompanyId());
        store.getPlacements().add(placement);

        int cancelled = autoCancelOtherApplications(application);
        return Result.ok("Approved. Placement " + placement.getPlacementId()
                + " created; " + cancelled + " other application(s) auto-cancelled.");
    }

    private int autoCancelOtherApplications(Application approved) {
        int cancelled = 0;
        for (Application a : store.findApplicationsByStudent(approved.getStudentId())) {
            if (!a.getApplicationId().equals(approved.getApplicationId())
                    && a.getStatus() == ApplicationStatus.PENDING) {
                a.setStatus(ApplicationStatus.CANCELLED);
                cancelled++;
            }
        }
        return cancelled;
    }

    public Result rejectApplication(String applicationId) {
        Application application = store.findApplication(applicationId);
        if (application == null) {
            return Result.fail("Application not found.");
        }
        if (!application.isPending()) {
            return Result.fail("Only Pending applications can be rejected (current: "
                    + application.getStatus() + ").");
        }
        application.setStatus(ApplicationStatus.REJECTED);
        return Result.ok("Application " + applicationId + " rejected.");
    }

    // ---- Academic supervisor assignment -----------------------------------

    public List<AcademicSupervisor> getAcademicSupervisors() {
        return store.getAcademicSupervisors();
    }

    public List<Placement> getPlacements() {
        return store.getPlacements();
    }

    public Result assignAcademicSupervisor(String placementId, String supervisorUserId) {
        Placement placement = store.findPlacement(placementId);
        if (placement == null) {
            return Result.fail("Placement not found.");
        }
        AcademicSupervisor supervisor = store.findAcademicSupervisor(supervisorUserId);
        if (supervisor == null) {
            return Result.fail("Academic supervisor not found.");
        }
        placement.setAcademicSupervisorId(supervisor.getUserId());
        return Result.ok("Assigned " + supervisor.getName() + " to placement " + placementId + ".");
    }

    // ---- Summary dashboard -------------------------------------------------

    /** Aggregated counts for the Coordinator summary view. */
    public Summary buildSummary() {
        Summary s = new Summary();
        for (Application a : store.getApplications()) {
            s.totalApplications++;
            switch (a.getStatus()) {
                case PENDING -> s.pending++;
                case APPROVED -> s.approved++;
                case REJECTED -> s.rejected++;
                case CANCELLED -> s.cancelled++;
            }
        }
        s.approvedPlacements = store.getPlacements().size();
        for (WeeklyReport r : store.getWeeklyReports()) {
            if (r.getStatus() == ReportStatus.REVIEWED
                    || r.getStatus() == ReportStatus.REVISION_REQUIRED) {
                s.reviewedReports++;
            }
        }
        s.submittedEvaluations = store.getFinalEvaluations().size();
        return s;
    }

    /** Immutable-ish counts holder for the summary dashboard. */
    public static final class Summary {
        public int totalApplications;
        public int pending;
        public int approved;
        public int rejected;
        public int cancelled;
        public int approvedPlacements;
        public int reviewedReports;
        public int submittedEvaluations;
    }

    private int nextCompanySeq() {
        // Continue past seeded CO001/CO002.
        companySeq = Math.max(companySeq, store.getCompanies().size());
        return ++companySeq;
    }

    private int nextOpportunitySeq() {
        opportunitySeq = Math.max(opportunitySeq, store.getOpportunities().size());
        return ++opportunitySeq;
    }
}
