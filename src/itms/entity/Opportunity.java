package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; An internship position offered by a {@link Company}.
 * {@code capacity} is the maximum number of students that can be approved
 * into this position.
 */
public class Opportunity {

    private final String opportunityId;
    private String companyId;
    private String position;
    private int capacity;

    public Opportunity(String opportunityId, String companyId, String position, int capacity) {
        this.opportunityId = opportunityId;
        this.companyId = companyId;
        this.position = position;
        this.capacity = capacity;
    }

    public String getOpportunityId() {
        return opportunityId;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return position + " (" + opportunityId + ")";
    }
}
