package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; Industry (company) supervisor account, linked to a company.
 */
public class CompanySupervisor extends User {

    private final String staffId;
    private final String companyId;

    public CompanySupervisor(String userId, String name, String email,
                             String staffId, String companyId) {
        super(userId, name, email);
        this.staffId = staffId;
        this.companyId = companyId;
    }

    @Override
    public String getRole() {
        return "Company Supervisor";
    }

    public String getStaffId() {
        return staffId;
    }

    public String getCompanyId() {
        return companyId;
    }
}
