package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; Academic (university) supervisor account.
 */
public class AcademicSupervisor extends User {

    private final String staffId;
    private final String department;

    public AcademicSupervisor(String userId, String name, String email,
                              String staffId, String department) {
        super(userId, name, email);
        this.staffId = staffId;
        this.department = department;
    }

    @Override
    public String getRole() {
        return "Academic Supervisor";
    }

    public String getStaffId() {
        return staffId;
    }

    public String getDepartment() {
        return department;
    }
}
