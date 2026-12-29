package itms.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * &lt;&lt;entity&gt;&gt; Shared in-memory data store. Holds every entity list and
 * provides lookup + id-generation helpers used by all controllers. Seeded on
 * startup by {@link #seedSampleData()} with records that exercise every
 * workflow and edge case described in the specification (§6).
 *
 * <p>No external database is used (per the technical constraints); all state
 * lives in {@link ArrayList}s for the lifetime of the run.</p>
 */
public class DataStore {

    // ---- Entity collections ------------------------------------------------
    private final List<Student> students = new ArrayList<>();
    private final List<Coordinator> coordinators = new ArrayList<>();
    private final List<AcademicSupervisor> academicSupervisors = new ArrayList<>();
    private final List<CompanySupervisor> companySupervisors = new ArrayList<>();
    private final List<Company> companies = new ArrayList<>();
    private final List<Opportunity> opportunities = new ArrayList<>();
    private final List<Application> applications = new ArrayList<>();
    private final List<Placement> placements = new ArrayList<>();
    private final List<WeeklyReport> weeklyReports = new ArrayList<>();
    private final List<FinalEvaluation> finalEvaluations = new ArrayList<>();

    // ---- Simple id sequences ----------------------------------------------
    private int applicationSeq = 0;
    private int placementSeq = 0;
    private int reportSeq = 0;
    private int evaluationSeq = 0;

    // ---- Collection accessors ---------------------------------------------
    public List<Student> getStudents() { return students; }
    public List<Coordinator> getCoordinators() { return coordinators; }
    public List<AcademicSupervisor> getAcademicSupervisors() { return academicSupervisors; }
    public List<CompanySupervisor> getCompanySupervisors() { return companySupervisors; }
    public List<Company> getCompanies() { return companies; }
    public List<Opportunity> getOpportunities() { return opportunities; }
    public List<Application> getApplications() { return applications; }
    public List<Placement> getPlacements() { return placements; }
    public List<WeeklyReport> getWeeklyReports() { return weeklyReports; }
    public List<FinalEvaluation> getFinalEvaluations() { return finalEvaluations; }

    /** All accounts across every role, for the Role Selection screen. */
    public List<User> getAllUsers() {
        List<User> all = new ArrayList<>();
        all.addAll(students);
        all.addAll(coordinators);
        all.addAll(academicSupervisors);
        all.addAll(companySupervisors);
        return all;
    }

    // ---- Id generators -----------------------------------------------------
    public String nextApplicationId() { return String.format("APP%03d", ++applicationSeq); }
    public String nextPlacementId() { return String.format("PLC%03d", ++placementSeq); }
    public String nextReportId() { return String.format("RPT%03d", ++reportSeq); }
    public String nextEvaluationId() { return String.format("EVL%03d", ++evaluationSeq); }

    // ---- Lookup helpers ----------------------------------------------------
    public Student findStudent(String studentId) {
        for (Student s : students) {
            if (s.getStudentId().equals(studentId) || s.getUserId().equals(studentId)) {
                return s;
            }
        }
        return null;
    }

    public AcademicSupervisor findAcademicSupervisor(String id) {
        for (AcademicSupervisor a : academicSupervisors) {
            if (a.getUserId().equals(id) || a.getStaffId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public CompanySupervisor findCompanySupervisor(String id) {
        for (CompanySupervisor c : companySupervisors) {
            if (c.getUserId().equals(id) || c.getStaffId().equals(id)) {
                return c;
            }
        }
        return null;
    }

    /** Company supervisor account with this email (case-insensitive), or null. */
    public CompanySupervisor findCompanySupervisorByEmail(String email) {
        for (CompanySupervisor c : companySupervisors) {
            if (c.getEmail().equalsIgnoreCase(email)) {
                return c;
            }
        }
        return null;
    }

    /** Creates a company supervisor account with the next free ids (U-Mn / M00n). */
    public CompanySupervisor addCompanySupervisor(String name, String email, String companyId) {
        int number = companySupervisors.size() + 1;
        CompanySupervisor supervisor = new CompanySupervisor("U-M" + number, name, email,
                String.format("M%03d", number), companyId);
        companySupervisors.add(supervisor);
        return supervisor;
    }

    public Company findCompany(String companyId) {
        for (Company c : companies) {
            if (c.getCompanyId().equals(companyId)) {
                return c;
            }
        }
        return null;
    }

    public Opportunity findOpportunity(String opportunityId) {
        for (Opportunity o : opportunities) {
            if (o.getOpportunityId().equals(opportunityId)) {
                return o;
            }
        }
        return null;
    }

    public Application findApplication(String applicationId) {
        for (Application a : applications) {
            if (a.getApplicationId().equals(applicationId)) {
                return a;
            }
        }
        return null;
    }

    public Placement findPlacement(String placementId) {
        for (Placement p : placements) {
            if (p.getPlacementId().equals(placementId)) {
                return p;
            }
        }
        return null;
    }

    /** The single approved placement held by a student, or null. */
    public Placement findPlacementByStudent(String studentId) {
        for (Placement p : placements) {
            if (p.getStudentId().equals(studentId)) {
                return p;
            }
        }
        return null;
    }

    public List<Application> findApplicationsByStudent(String studentId) {
        List<Application> result = new ArrayList<>();
        for (Application a : applications) {
            if (a.getStudentId().equals(studentId)) {
                result.add(a);
            }
        }
        return result;
    }

    public List<WeeklyReport> findReportsByPlacement(String placementId) {
        List<WeeklyReport> result = new ArrayList<>();
        for (WeeklyReport r : weeklyReports) {
            if (r.getPlacementId().equals(placementId)) {
                result.add(r);
            }
        }
        return result;
    }

    public FinalEvaluation findEvaluationByPlacement(String placementId) {
        for (FinalEvaluation e : finalEvaluations) {
            if (e.getPlacementId().equals(placementId)) {
                return e;
            }
        }
        return null;
    }

    /** Number of approved placements already drawn from an opportunity. */
    public int countApprovedForOpportunity(String opportunityId) {
        int count = 0;
        for (Placement p : placements) {
            if (p.getOpportunityId().equals(opportunityId)) {
                count++;
            }
        }
        return count;
    }

    /** Remaining slots for an opportunity (capacity minus approved placements). */
    public int remainingSlots(Opportunity opportunity) {
        return opportunity.getCapacity() - countApprovedForOpportunity(opportunity.getOpportunityId());
    }

    // ---- Sample data -------------------------------------------------------

    /**
     * Seeds realistic records so every workflow and edge case is demonstrable
     * immediately (spec §6). Covers: multiple pending apps for one student,
     * a capacity-1 opportunity, an approved placement with mixed-status weekly
     * reports and no company supervisor yet, and an approved placement with a
     * company supervisor already linked (for evaluation + duplicate tests).
     */
    public void seedSampleData() {
        // --- Users ----------------------------------------------------------
        Student alice = new Student("U-S1", "Alice Tan", "alice@student.mmu.edu.my", "S001", "BCS");
        Student bob = new Student("U-S2", "Bob Lim", "bob@student.mmu.edu.my", "S002", "BIT");
        Student chen = new Student("U-S3", "Chen Wei", "chen@student.mmu.edu.my", "S003", "BSE");
        students.add(alice);
        students.add(bob);
        students.add(chen);
        students.add(new Student("U-S4", "Devi Raman", "devi@student.mmu.edu.my", "S004", "BCS"));

        coordinators.add(new Coordinator("U-C1", "Dr. Maria Gomez", "maria@mmu.edu.my", "C001"));

        AcademicSupervisor asup1 = new AcademicSupervisor("U-A1", "Prof. Raj Kumar",
                "raj@mmu.edu.my", "A001", "FCI");
        AcademicSupervisor asup2 = new AcademicSupervisor("U-A2", "Dr. Siti Aminah",
                "siti@mmu.edu.my", "A002", "FCI");
        academicSupervisors.add(asup1);
        academicSupervisors.add(asup2);

        CompanySupervisor csup1 = new CompanySupervisor("U-M1", "Mr. David Ng",
                "david@techsol.com", "M001", "CO001");
        CompanySupervisor csup2 = new CompanySupervisor("U-M2", "Ms. Priya Nair",
                "priya@innodata.com", "M002", "CO002");
        companySupervisors.add(csup1);
        companySupervisors.add(csup2);

        // --- Companies ------------------------------------------------------
        companies.add(new Company("CO001", "TechSol Sdn Bhd", "Cyberjaya, Selangor", "Software"));
        companies.add(new Company("CO002", "InnoData Analytics", "Bangsar South, KL", "Data Science"));

        // --- Opportunities (OPP003 has capacity 1 for capacity-rejection test)
        opportunities.add(new Opportunity("OPP001", "CO001", "Junior Software Engineer", 2));
        opportunities.add(new Opportunity("OPP002", "CO002", "Data Analyst Intern", 2));
        opportunities.add(new Opportunity("OPP003", "CO001", "DevOps Trainee", 1));

        // --- Applications ---------------------------------------------------
        // Alice has multiple pending apps -> approve one, others auto-cancel.
        applications.add(new Application(nextApplicationId(), "S001", "OPP001")); // APP001
        applications.add(new Application(nextApplicationId(), "S001", "OPP002")); // APP002
        // Bob's other application, auto-cancelled when APP005 was approved.
        applications.add(new Application(nextApplicationId(), "S002", "OPP003",
                ApplicationStatus.CANCELLED)); // APP003

        // --- Pre-approved placement for Chen (demo data for Roles 3 & 4) ----
        // Chen already approved on OPP001 with an academic supervisor assigned,
        // but NO company supervisor yet (Academic Supervisor will record one).
        Application chenApp = new Application(nextApplicationId(), "S003", "OPP001",
                ApplicationStatus.APPROVED); // APP004
        applications.add(chenApp);
        Placement chenPlacement = new Placement(nextPlacementId(), "S003", "OPP001", "CO001"); // PLC001
        chenPlacement.setAcademicSupervisorId("U-A1"); // supervised by Prof. Raj
        placements.add(chenPlacement);

        // Weekly reports for Chen's placement: one of each status.
        weeklyReports.add(new WeeklyReport(nextReportId(), chenPlacement.getPlacementId(), 1,
                "Onboarding, environment setup, and team introductions.",
                ReportStatus.REVIEWED, "Good start, keep it up."));
        weeklyReports.add(new WeeklyReport(nextReportId(), chenPlacement.getPlacementId(), 2,
                "Began working on the billing module bug backlog.",
                ReportStatus.REVISION_REQUIRED, "Please add more technical detail and metrics."));
        weeklyReports.add(new WeeklyReport(nextReportId(), chenPlacement.getPlacementId(), 3,
                "Implemented unit tests for the billing module.",
                ReportStatus.PENDING, ""));

        // --- Second approved placement WITH a company supervisor linked -----
        // Bob is also approved on OPP002 with both supervisors, so the Company
        // Supervisor can submit a final evaluation (and test duplicate block).
        Application bobApp = new Application(nextApplicationId(), "S002", "OPP002",
                ApplicationStatus.APPROVED); // APP005
        applications.add(bobApp);
        Placement bobPlacement = new Placement(nextPlacementId(), "S002", "OPP002", "CO002"); // PLC002
        bobPlacement.setAcademicSupervisorId("U-A2");   // Dr. Siti
        bobPlacement.setCompanySupervisorId("U-M2");    // Ms. Priya -> visible to her
        placements.add(bobPlacement);
        weeklyReports.add(new WeeklyReport(nextReportId(), bobPlacement.getPlacementId(), 1,
                "Data cleaning and exploratory analysis of sales dataset.",
                ReportStatus.REVIEWED, "Well documented."));

        // Devi applies to the capacity-1 opportunity (pending). Have Alice apply
        // to OPP003 too, approve one, and the other hits the capacity rule.
        applications.add(new Application(nextApplicationId(), "S004", "OPP003")); // APP006
    }
}
