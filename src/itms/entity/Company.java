package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; A company that offers internship opportunities.
 */
public class Company {

    private final String companyId;
    private String name;
    private String address;
    private String industry;

    public Company(String companyId, String name, String address, String industry) {
        this.companyId = companyId;
        this.name = name;
        this.address = address;
        this.industry = industry;
    }

    public String getCompanyId() {
        return companyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    @Override
    public String toString() {
        return name + " (" + companyId + ")";
    }
}
