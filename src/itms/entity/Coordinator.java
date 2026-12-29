package itms.entity;

/**
 * &lt;&lt;entity&gt;&gt; Industrial Training Coordinator account.
 */
public class Coordinator extends User {

    private final String staffId;

    public Coordinator(String userId, String name, String email, String staffId) {
        super(userId, name, email);
        this.staffId = staffId;
    }

    @Override
    public String getRole() {
        return "Coordinator";
    }

    public String getStaffId() {
        return staffId;
    }
}
